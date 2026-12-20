import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class TournamentSystem<P extends Comparable<P>> {
    private static final int WIN = 200;
    private final Map<String, List<MatchResult<P>>> arenas = new TreeMap<>();

    private List<MatchResult<P>> all() {
        return arenas.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    public static int getWin() {
        return WIN;
    }

    public void addMatch(String arena, MatchResult<P> m) {
        arenas.computeIfAbsent(arena, k -> new ArrayList<>()).add(m);
    }

    // 1
    public List<MatchResult<P>> topWins(String gameMode, int limit) {
        Comparator<MatchResult<P>> c =
                Comparator.comparingInt(MatchResult<P>::getPoints).reversed()
                        .thenComparingInt(MatchResult<P>::getDurationSec)
                        .thenComparing(MatchResult<P>::getPlayer);

        return all().stream()
                .filter(m -> m.getGameMode().equals(gameMode) && m.isWin())
                .sorted(c)
                .limit(limit)
                .collect(Collectors.toList());
    }

    // 2
    public Map<P, Integer> bestTotalPointsByPlayer() {
        return all().stream()
                .collect(Collectors.groupingBy(
                        MatchResult<P>::getPlayer,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toMap(
                                        MatchResult<P>::getGameMode,
                                        MatchResult<P>::getPoints,
                                        Integer::max
                                ),
                                map -> map.values().stream()
                                        .mapToInt(Integer::intValue)
                                        .sum()
                        )
                ));
    }

    // 3
    public Map<String, Set<P>> winnersByArena() {
        return arenas.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .filter(MatchResult<P>::isWin)
                                .map(MatchResult<P>::getPlayer)
                                .collect(Collectors.toCollection(TreeSet::new)),
                        (s1, s2) -> s1,
                        TreeMap::new
                ));
    }

    // 4
    public int countWinsConcurrently(String gameMode) throws InterruptedException {
        List<ArenaWinCounter<P>> threads = new ArrayList<>();
        for (List<MatchResult<P>> arenaMatches : arenas.values()) {
            ArenaWinCounter<P> counter = new ArenaWinCounter<>(arenaMatches, gameMode);
            threads.add(counter);
            counter.start();
        }
        int totalWins = 0;
        for (ArenaWinCounter<P> thread : threads) {
            thread.join();
            totalWins += thread.getCount();
        }
        return totalWins;
    }

    // 5
    public Map<P, Integer> bestPointsByPlayerConcurrently(String gameMode) throws InterruptedException {
        Map<P, Integer> bestPoints = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();

        for (List<MatchResult<P>> arenaMatches : arenas.values()) {
            Thread thread = new Thread(() -> {
                for (MatchResult<P> match : arenaMatches) {
                    if (match.getGameMode().equals(gameMode)) {
                        bestPoints.merge(match.getPlayer(), match.getPoints(), Integer::max);
                    }
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        return new TreeMap<>(bestPoints);
    }

    // 6
    public Map<String, Integer> totalMatchesByMode(int numThreads) throws InterruptedException {
        List<MatchResult<P>> allMatches = all();
        int total = allMatches.size();
        Map<String, Integer> countByMode = new ConcurrentHashMap<>();

        if (total == 0 || numThreads <= 0) {
            return new TreeMap<>();
        }

        int threadsToUse = Math.min(numThreads, total);
        int chunkSize = (total + threadsToUse - 1) / threadsToUse;
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < threadsToUse; i++) {
            int start = i * chunkSize;
            if (start >= total) break;
            int end = Math.min(start + chunkSize, total);
            List<MatchResult<P>> part = allMatches.subList(start, end);

            Thread thread = new Thread(() -> {
                for (MatchResult<P> result : part) {
                    countByMode.merge(result.getGameMode(), 1, Integer::sum);
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        return new TreeMap<>(countByMode);
    }

    // 7
    public void updateGlobalBoard(GlobalBoard<P> board) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (List<MatchResult<P>> arenaMatches : arenas.values()) {
            Thread thread = new Thread(() -> {
                for (MatchResult<P> match : arenaMatches) {
                    board.record(match);
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }

    // 8
    public Map<String, Double> winRateByArena() throws InterruptedException, ExecutionException {
        if (arenas.isEmpty()) {
            return new TreeMap<>();
        }

        Map<String, Future<Double>> futures = new TreeMap<>();
        ExecutorService executor = Executors.newFixedThreadPool(arenas.size());
        try {
            for (Map.Entry<String, List<MatchResult<P>>> entry : arenas.entrySet()) {
                String arena = entry.getKey();
                List<MatchResult<P>> results = entry.getValue();
                Callable<Double> task = () -> {
                    if (results.isEmpty()) return 0.0;
                    return (double) results.stream().filter(MatchResult<P>::isWin).count() / results.size();
                };
                futures.put(arena, executor.submit(task));
            }

            Map<String, Double> result = new TreeMap<>();
            for (Map.Entry<String, Future<Double>> entry : futures.entrySet()) {
                result.put(entry.getKey(), entry.getValue().get());
            }
            return result;
        } finally {
            executor.shutdown();
        }
    }

    // 9
    public TournamentStats<P> collectTournamentStats(int numThreads) throws InterruptedException {
        TournamentStats<P> stats = new TournamentStats<>();
        List<MatchResult<P>> allMatches = all();
        if (allMatches.isEmpty() || numThreads <= 0) {
            return stats;
        }

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        try {
            for (MatchResult<P> match : allMatches) {
                executor.submit(() -> stats.update(match));
            }
        } finally {
            executor.shutdown();
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        }
        return stats;
    }

    // 10
    public Map<String, P> mvpByMode(int numThreads) throws InterruptedException {
        List<MatchResult<P>> allMatches = all();
        int total = allMatches.size();
        Map<String, P> result = new TreeMap<>();

        if (total == 0 || numThreads <= 0) {
            return result;
        }

        int threadsToUse = Math.min(numThreads, total);
        int chunkSize = (total + threadsToUse - 1) / threadsToUse;
        ExecutorService executor = Executors.newFixedThreadPool(threadsToUse);

        ConcurrentHashMap<String, ConcurrentHashMap<P, Integer>> pointsByModeAndPlayer = new ConcurrentHashMap<>();

        try {
            for (int i = 0; i < threadsToUse; i++) {
                int start = i * chunkSize;
                if (start >= total) break;
                int end = Math.min(start + chunkSize, total);
                List<MatchResult<P>> part = allMatches.subList(start, end);

                executor.submit(() -> {
                    for (MatchResult<P> match : part) {
                        pointsByModeAndPlayer
                                .computeIfAbsent(match.getGameMode(), k -> new ConcurrentHashMap<>())
                                .merge(match.getPlayer(), match.getPoints(), Integer::sum);
                    }
                });
            }
        } finally {
            executor.shutdown();
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        }

        for (Map.Entry<String, ConcurrentHashMap<P, Integer>> modeEntry : pointsByModeAndPlayer.entrySet()) {
            String gameMode = modeEntry.getKey();
            ConcurrentHashMap<P, Integer> playerPoints = modeEntry.getValue();

            P mvp = playerPoints.entrySet().stream()
                    .min(Comparator.<Map.Entry<P,Integer>>comparingInt(Map.Entry::getValue).reversed()
                            .thenComparing(Map.Entry::getKey))
                    .map(Map.Entry::getKey)
                    .orElse(null);

            if (mvp != null) {
                result.put(gameMode, mvp);
            }
        }

        return result;
    }
}

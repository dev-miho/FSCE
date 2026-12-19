import jdk.jfr.consumer.EventStream;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.function.Function;

public class DataCenterSystem <T extends Comparable<T>> {
    private Map<String, List<Event<T>>> servers = new TreeMap<>();

    public void addEvent(String serverId, Event<T> event){
        servers.computeIfAbsent(serverId,_ -> new ArrayList<>()).add(event);
    }
    public List<Event<T>> filterAndSort(Predicate<Event<T>> condition, Comparator<Event<T>> order){
        return servers.values().stream()
                .flatMap(List::stream)
                .filter(condition)
                .sorted(order)
                .toList();
    }
    public Map<String, T> maxValueByCategory(){
        return servers.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.groupingBy(
                        Event::getCategory,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(Comparator.comparing(Event::getValue)),
                                opt -> opt.map(Event::getValue).orElse(null)
                        )
                ));
    }
    public Map<String, Double> averageCriticalScoreByServer(){
        return servers.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue()
                                .stream().mapToInt(Event::getScore)
                                .average().orElse(0.0),
                        (a,b) -> a,
                        TreeMap::new
                ));
    }
    public int countEventsConcurrently(Predicate<Event<T>> condition) throws InterruptedException {
        List<EventCounter<T>> counters = new ArrayList<>();

        for (List<Event<T>> serverEvents : servers.values()) {
            EventCounter<T> counter = new EventCounter<>(serverEvents, condition);
            counters.add(counter);
            counter.start();
        }

        int total = 0;
        for (EventCounter<T> counter : counters) {
            counter.join();
            total += counter.getCount();
        }

        return total;
    }

    public Map<String, Integer> countByCategoryConcurrently(int numThreads) throws InterruptedException {
        List<Event<T>> allEvents = servers.values().stream()
                .flatMap(List::stream)
                .toList();

        int total = allEvents.size();
        if (total == 0 || numThreads <= 0) {
            return new TreeMap<>();
        }

        int actualThreads = Math.min(numThreads, total);
        Map<String, Integer> counts = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();
        int chunkSize = (total + actualThreads - 1) / actualThreads;

        for (int i = 0; i < actualThreads; i++) {
            int start = i * chunkSize;
            if (start >= total) {
                break;
            }
            int end = Math.min(start + chunkSize, total);
            List<Event<T>> part = allEvents.subList(start, end);

            Thread thread = new Thread(() -> {
                for (Event<T> e : part) {
                    counts.merge(e.getCategory(), 1, Integer::sum);
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        return new TreeMap<>(counts);
    }
    public Map<String, T> maxValueByServer() throws InterruptedException, ExecutionException {
        if (servers.isEmpty()) {
            return new TreeMap<>();
        }

        ExecutorService executor = Executors.newFixedThreadPool(servers.size());
        Map<String, Future<Optional<T>>> futures = new TreeMap<>();

        try {
            for (Map.Entry<String, List<Event<T>>> entry : servers.entrySet()) {
                String serverId = entry.getKey();
                List<Event<T>> serverEvents = entry.getValue();

                Callable<Optional<T>> task = () -> serverEvents.stream()
                        .map(Event::getValue)
                        .max(Comparator.naturalOrder());

                futures.put(serverId, executor.submit(task));
            }

            Map<String, T> result = new TreeMap<>();
            for (Map.Entry<String, Future<Optional<T>>> entry : futures.entrySet()) {
                Optional<T> maxVal = entry.getValue().get();
                maxVal.ifPresent(val -> result.put(entry.getKey(), val));
            }

            return result;
        } finally {
            executor.shutdown();
        }
    }
    public EventStats<T> collectStats(int numThreads) throws InterruptedException {
        EventStats<T> stats = new EventStats<>();
        List<Event<T>> allEvents = servers.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());

        if (allEvents.isEmpty() || numThreads <= 0) {
            return stats;
        }

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        try {
            for (Event<T> e : allEvents) {
                executor.submit(() -> stats.record(e));
            }
        } finally {
            executor.shutdown();

        }

        return stats;
    }
    public Map<String, Event<T>> bestEventByCategory(int numThreads) throws InterruptedException {
        List<Event<T>> allEvents = servers.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());

        int total = allEvents.size();
        if (total == 0 || numThreads <= 0) {
            return new TreeMap<>();
        }

        int actualThreads = Math.min(numThreads, total);
        Map<String, Event<T>> bestByCategory = new ConcurrentHashMap<>();
        ExecutorService executor = Executors.newFixedThreadPool(actualThreads);
        int chunkSize = (total + actualThreads - 1) / actualThreads;

        try {
            for (int i = 0; i < actualThreads; i++) {
                int start = i * chunkSize;
                if (start >= total) {
                    break;
                }
                int end = Math.min(start + chunkSize, total);
                List<Event<T>> part = allEvents.subList(start, end);

                executor.submit(() -> {
                    for (Event<T> e : part) {
                        bestByCategory.merge(e.getCategory(), e, (existing, candidate) -> {
                            int cmp = candidate.getValue().compareTo(existing.getValue());
                            if (cmp > 0) {
                                return candidate;
                            }
                            if (cmp == 0 && candidate.getId().compareTo(existing.getId()) < 0) {
                                return candidate;
                            }
                            return existing;
                        });
                    }
                });
            }
        } finally {
            executor.shutdown();

        }

        return new TreeMap<>(bestByCategory);
    }
    public <R> Map<String, List<R>> mapEventsByServer(
            Function<? super Event<T>, ? extends R> mapper,
            int numThreads
    ) throws InterruptedException, ExecutionException {
        if (servers.isEmpty() || numThreads <= 0) {
            return new TreeMap<>();
        }

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        Map<String, Future<List<R>>> futures = new TreeMap<>();

        try {
            for (Map.Entry<String, List<Event<T>>> entry : servers.entrySet()) {
                String serverId = entry.getKey();
                List<Event<T>> serverEvents = entry.getValue();

                Callable<List<R>> task = () -> serverEvents.stream()
                        .map(mapper)
                        .collect(Collectors.toList());

                futures.put(serverId, executor.submit(task));
            }

            Map<String, List<R>> result = new TreeMap<>();
            for (Map.Entry<String, Future<List<R>>> entry : futures.entrySet()) {
                result.put(entry.getKey(), entry.getValue().get());
            }

            return result;
        } finally {
            executor.shutdown();
        }
    }

}

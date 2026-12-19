import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LabSystem {
    private static final int PASS = 50;
    private final Map<String, List<Submission>> rooms = new TreeMap<>();

    public void addSubmission(String room, Submission s) {
        rooms.computeIfAbsent(room, _ -> new ArrayList<>()).add(s);
    }

    private Stream<Submission> all() {
        return rooms.values().stream().flatMap(List::stream);
    }

    // 1
    public List<Submission> passedSubmissions(String task) {

        Comparator<Submission> bestSubmission = Comparator.comparingInt(Submission::getPoints).reversed()
                .thenComparing(Submission::getStudentId);
        
        return all().filter(t -> t.getTask().equals(task) && t.getPoints()>=PASS)
                .sorted(bestSubmission)
                .collect(Collectors.toList());
    }

    // 2
    public Map<String, Integer> totalPointsByStudent() {
        
        return all().collect(Collectors.groupingBy(
            Submission::getStudentId,
            TreeMap::new,
            Collectors.collectingAndThen(
                Collectors.toMap(
                    Submission::getTask,
                    Submission::getPoints,
                    Integer::max
                ),
                bestByTask -> bestByTask.values().stream()
                .mapToInt(Integer::intValue)
                .sum()
            )

        ));
    }

    // 3
    public int countPassedConcurrently() throws InterruptedException {
        List<RoomCounter> counters = new ArrayList<>();

        for (List<Submission> roomSubmissions : rooms.values()) {
            RoomCounter counter = new RoomCounter(roomSubmissions);
            counters.add(counter);
            counter.start();
        }

        int totalPassed = 0;
        for (RoomCounter counter : counters) {
            counter.join();
            totalPassed += counter.getPassed();
        }

        return totalPassed;
    }



    // 4
    public Map<String, Integer> bestPointsConcurrently(String task) throws InterruptedException {
       Map<String ,Integer> bestPoints = new ConcurrentHashMap<>();
       List<Thread> threads = new ArrayList<>();
       for(List<Submission> roomSubmissions : rooms.values()){
           Thread thread = new Thread(() -> {
               for(Submission s : roomSubmissions){
                   if(s.getTask().equals(task)){
                       bestPoints.merge(s.getStudentId(),s.getPoints(),Integer::max);
                   }
               }
           });
           threads.add(thread);
           thread.start();
       }
       for(Thread thread : threads){
           thread.join();
       }
        return new TreeMap<>(bestPoints);
    }

    // 5
    public Map<String, Integer> countSubmissionsByTask(int numThreads) throws InterruptedException {
        List<Submission> allSubmissions = all().toList();
        int total = allSubmissions.size();
        if (total == 0 || numThreads <= 0) {
            return new TreeMap<>();
        }
        Map<String, Integer> counts = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();
        int chunkSize = (total+numThreads-1)/numThreads;
        for(int i = 0; i < numThreads; i++){
            int start = i*chunkSize;
            if(start >= total){
                break;
            }
            int end = Math.min(start + chunkSize, total);
            List<Submission> part = allSubmissions.subList(start, end);
           Thread thread = new Thread(() -> {
              for(Submission s : part){
                  counts.merge(s.getTask(),1,Integer::sum);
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

    // 6
    public Map<String, Double> averagePointsByRoom() throws InterruptedException, ExecutionException {
        if (rooms.isEmpty()) {
            return new TreeMap<>();
        }
        ExecutorService executor = Executors.newFixedThreadPool(rooms.size());
        Map<String, Future<Double>> futures = new TreeMap<>();
        try{
            for (Map.Entry<String,List<Submission>> entry : rooms.entrySet()) {
                String roomName = entry.getKey();
                List<Submission> roomSubmissions = entry.getValue();
                Callable<Double> task = () -> roomSubmissions.stream()
                        .mapToInt(Submission::getPoints)
                        .average()
                        .orElse(0.0);

                futures.put(roomName, executor.submit(task));
            }
            Map<String, Double> result = new TreeMap<>();
            for (Map.Entry<String, Future<Double>> entry : futures.entrySet()) {
                result.put(entry.getKey(), entry.getValue().get());
            }
            return result;
        }finally {
            executor.shutdown();
        }

    }

    // 7
    public int countPassedWithSharedCounter() throws InterruptedException {
        SharedCounter sharedCounter = new SharedCounter();
        List<Thread> threads = new ArrayList<>();
        for(List<Submission> roomSubmissions : rooms.values()){
            Thread thread = new Thread(() -> {
                for(Submission s : roomSubmissions){
                    if(s.getPoints()>=PASS){
                        sharedCounter.increment();
                    }
                }
            });
            threads.add(thread);
            thread.start();
        }
        for(Thread thread : threads){
            thread.join();
        }

        return sharedCounter.get();
    }
    public Map<String, Integer> passedStudentsByRoom() throws InterruptedException, ExecutionException {
        if (rooms.isEmpty()) {
            return new TreeMap<>();
        }

        ExecutorService executor = Executors.newFixedThreadPool(rooms.size());
        Map<String, Future<Integer>> futures = new TreeMap<>();

        try {
            for (Map.Entry<String, List<Submission>> entry : rooms.entrySet()) {
                String roomName = entry.getKey();
                List<Submission> roomSubmissions = entry.getValue();

                Callable<Integer> task = () -> (int) roomSubmissions.stream()
                        .filter(s -> s.getPoints() >= PASS)
                        .map(Submission::getStudentId)
                        .distinct()
                        .count();

                futures.put(roomName, executor.submit(task));
            }

            Map<String, Integer> result = new TreeMap<>();
            for (Map.Entry<String, Future<Integer>> entry : futures.entrySet()) {
                result.put(entry.getKey(), entry.getValue().get());
            }

            return result;
        } finally {
            executor.shutdown();
        }
    }
    public Statistics collectStatistics(int numThreads){
        Statistics stats = new Statistics();
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        List<Submission> allSubmissions = all().toList();
        if (allSubmissions.isEmpty() || numThreads <= 0) {
            return stats;
        }
        try{
            for  (Submission s : allSubmissions){
                executor.submit(() -> {stats.record(s);});
            }
        }finally {
            executor.shutdown();
        }
        return stats;
    }
    public Map<String, String> bestStudentByTask(int numThreads) throws InterruptedException {
        List<Submission> allSubmissions = all().toList();
        int total = allSubmissions.size();

        if (total == 0 || numThreads <= 0) {
            return new TreeMap<>();
        }

        Map<String, Submission> bestByTask = new ConcurrentHashMap<>();
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        int chunkSize = (total + numThreads - 1) / numThreads;

        try {
            for (int i = 0; i < numThreads; i++) {
                int start = i * chunkSize;
                if (start >= total) {
                    break;
                }
                int end = Math.min(start + chunkSize, total);
                List<Submission> part = allSubmissions.subList(start, end);

                executor.submit(() -> {
                    for (Submission s : part) {
                        bestByTask.merge(s.getTask(), s, (existing, candidate) -> {
                            if (candidate.getPoints() > existing.getPoints()) {
                                return candidate;
                            }
                            if (candidate.getPoints() == existing.getPoints()
                                    && candidate.getStudentId().compareTo(existing.getStudentId()) < 0) {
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

        Map<String, String> result = new TreeMap<>();
        for (Map.Entry<String, Submission> entry : bestByTask.entrySet()) {
            result.put(entry.getKey(), entry.getValue().getStudentId());
        }

        return result;
    }
}

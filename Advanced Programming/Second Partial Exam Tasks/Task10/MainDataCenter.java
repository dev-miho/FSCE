import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

public class MainDataCenter {
    public static void main(String[] args) throws Exception {
        DataCenterSystem<Double> dc = new DataCenterSystem<>();

        // Сервер SRV-A (критични и некритични, иста вредност за проверка на tie-break по id)
        dc.addEvent("SRV-A", new Event<>("E01", "CPU", 85.5, 70));
        dc.addEvent("SRV-A", new Event<>("E02", "CPU", 85.5, 60)); // иста вредност, поголем id
        dc.addEvent("SRV-A", new Event<>("E03", "NET", 42.0, 40));
        dc.addEvent("SRV-A", new Event<>("E04", "IO",  65.0, 90));

        // Сервер SRV-B
        dc.addEvent("SRV-B", new Event<>("E05", "NET", 99.1, 80));
        dc.addEvent("SRV-B", new Event<>("E06", "CPU", 50.0, 55)); // некритичен

        // Сервер SRV-C (само некритичен настан)
        dc.addEvent("SRV-C", new Event<>("E07", "IO",  12.3, 20));

        // ===== Дел А =====
        System.out.println("1. filterAndSort (score >= 60, по score опаѓачки):");
        System.out.println(dc.filterAndSort(
                e -> e.getScore() >= 60,
                Comparator.comparingInt(Event<Double>::getScore).reversed()
                        .thenComparing(Event::getId)
        ));

        System.out.println("\n2. maxValueByCategory:");
        System.out.println(dc.maxValueByCategory());

        System.out.println("\n3. averageCriticalScoreByServer:");
        dc.averageCriticalScoreByServer().forEach(
                (srv, avg) -> System.out.printf(Locale.US, "%s: %.2f%n", srv, avg)
        );

        System.out.println("\n4. countEventsConcurrently (category == CPU):");
        System.out.println(dc.countEventsConcurrently(e -> e.getCategory().equals("CPU")));

        System.out.println("\n5. countByCategoryConcurrently (3 threads):");
        System.out.println(dc.countByCategoryConcurrently(3));
        System.out.println("5b. countByCategoryConcurrently (20 threads > total):");
        System.out.println(dc.countByCategoryConcurrently(20));

        System.out.println("\n6. countCriticalWithSharedCounter:");
        System.out.println(dc.countCriticalWithSharedCounter());

        // ===== Дел Б =====
        System.out.println("\n7. maxValueByServer:");
        System.out.println(dc.maxValueByServer());

        System.out.println("\n8. collectStats (4 threads):");
        EventStats<Double> stats = dc.collectStats(4);
        System.out.println("total=" + stats.getTotal()
                + ", critical=" + stats.getCritical()
                + ", maxEvent=" + stats.getMaxEvent());

        System.out.println("\n9. bestEventByCategory (3 threads):");
        System.out.println(dc.bestEventByCategory(3));

        System.out.println("\n10. mapEventsByServer (String summary, 3 threads):");
        Map<String, List<String>> mapped = dc.mapEventsByServer(
                e -> e.getId() + ":" + e.getCategory() + "=" + e.getValue(),
                3
        );
        mapped.forEach((srv, list) -> System.out.println(srv + " -> " + list));
    }
}
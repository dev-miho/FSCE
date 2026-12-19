import java.util.Locale;

public class Main {
    public static void main(String[] args) throws Exception {
        // пример податоци, менувајте ги за тестирање / sample data, change it while testing
        LabSystem system = new LabSystem();

        system.addSubmission("LAB117", new Submission("221001", "T1", 80));
        system.addSubmission("LAB117", new Submission("221001", "T1", 95));
        system.addSubmission("LAB117", new Submission("221002", "T1", 40));
        system.addSubmission("LAB117", new Submission("221002", "T2", 70));
        system.addSubmission("LAB138", new Submission("221003", "T1", 95));
        system.addSubmission("LAB138", new Submission("221003", "T2", 50));
        system.addSubmission("LAB138", new Submission("221001", "T2", 60));
        system.addSubmission("LAB200", new Submission("221004", "T1", 30));

        System.out.println(system.passedSubmissions("T1"));
        System.out.println(system.totalPointsByStudent());
        System.out.println(system.countPassedConcurrently());
        System.out.println(system.bestPointsConcurrently("T1"));
        System.out.println(system.countSubmissionsByTask(3));
        system.averagePointsByRoom().forEach(
                (room, avg) -> System.out.printf(Locale.US, "%s: %.2f%n", room, avg));
        System.out.println(system.countPassedWithSharedCounter());

        // Дел Б тестови
        System.out.println(system.passedStudentsByRoom());
        System.out.println(system.collectStatistics(4));
        System.out.println(system.bestStudentByTask(3));
    }
}
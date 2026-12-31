import java.util.*;

public class ScholarshipsTest2 {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Map<FIELD, Double> minAveragePerField = new HashMap<>();

        Map<FIELD, Double> minPercentagePassedPerField = new HashMap<>();

        for (int i = 0; i < FIELD.values().length; i++) {
            String line = sc.nextLine();
            String[] parts = line.split("\\s+");
            minAveragePerField.put(FIELD.values()[Integer.parseInt(parts[0])], Double.parseDouble(parts[1]));
            minPercentagePassedPerField.put(FIELD.values()[Integer.parseInt(parts[0])], Double.parseDouble(parts[2]));
        }

        ScholarshipSystem scholarshipSystem = new ScholarshipSystem(minAveragePerField, minPercentagePassedPerField);

        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            String[] parts = line.split("\\s+");

            if (line.startsWith("startApplication")) {
                int id = Integer.parseInt(parts[1]);
                String idNumber = parts[2];
                String faculty = parts[3];
                FIELD field = FIELD.valueOf(parts[4]);
                int passedCourses = Integer.parseInt(parts[5]);
                int totalCourses = Integer.parseInt(parts[6]);

                scholarshipSystem.startApplication(id, idNumber, faculty, field, passedCourses, totalCourses);
            } else if (line.startsWith("selectSocialStatusCriterion")) {
                int id = Integer.parseInt(parts[1]);
                int monthlyIncome = Integer.parseInt(parts[2]);
                int familyMembers = Integer.parseInt(parts[3]);
                boolean specialConditions = Boolean.parseBoolean(parts[4]);
                scholarshipSystem.selectSocialStatusCriterion(id, monthlyIncome, familyMembers, specialConditions);
            } else if (line.startsWith("selectHighAverageGradeCriterion")) {
                int id = Integer.parseInt(parts[1]);
                double averageGrade = Double.parseDouble(parts[2]);
                scholarshipSystem.markAsHighAverageCategory(id, averageGrade);
            } else if (line.startsWith("submitApplication")) {
                int id = Integer.parseInt(parts[1]);

                scholarshipSystem.submitApplication(id);

            } else if (line.startsWith("rankListPerFields")) {
                int n = Integer.parseInt(parts[1]);
                Map<FIELD, Integer> map = new HashMap<>();
                for (int i = 0; i < n; i++) {
                    String l = sc.nextLine();
                    String[] p = l.split("\\s+");
                    FIELD f = FIELD.valueOf(p[0]);
                    int x = Integer.parseInt(p[1]);
                    map.put(f, x);
                }
                System.out.println("RANK LISTS PER FIELDS");
                scholarshipSystem.rankListPerFields(map);
            } else if (line.startsWith("rankList")) {
                System.out.println("RANK LIST FOR ALL STUDENTS");
                int n = Integer.parseInt(parts[1]);
                scholarshipSystem.rankList(n);
            } else if (line.startsWith("statsPerField")) {
                System.out.println("AVERAGE POINTS PER FIELD");
                int n = Integer.parseInt(parts[1]);
                Map<FIELD, Integer> map = new HashMap<>();
                for (int i = 0; i < n; i++) {
                    String l = sc.nextLine();
                    String[] p = l.split("\\s+");
                    FIELD f = FIELD.valueOf(p[0]);
                    int x = Integer.parseInt(p[1]);
                    map.put(f, x);
                }
                scholarshipSystem.statsPerField(map).forEach((k, v) -> System.out.printf("%s -> %.2f\n", k.toString(), v));
            }
        }
    }
}

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class PayrollSystem {
    private List<Employee> employees = new ArrayList<>();
    private final Map<String, Double> hourlyRateByLevel;
    private final Map<String, Double> ticketRateByLevel;

    public PayrollSystem(Map<String, Double> hourlyRateByLevel, Map<String, Double> ticketRateByLevel) {
        this.hourlyRateByLevel = hourlyRateByLevel;
        this.ticketRateByLevel = ticketRateByLevel;
    }

    private Employee create(String line) {
        String[] parts = line.split(";");
        String type = parts[0];
        String id = parts[1];
        String level = parts[2];

        if (type.equals("H")) {
            double hours = Double.parseDouble(parts[3]);
            return new HourlyEmployee(id, level, hours, hourlyRateByLevel.get(level));
        } else {
            List<Integer> points = Arrays.stream(parts)
                    .skip(3)
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
            return new FreelanceEmployee(id, level, points, ticketRateByLevel.get(level));
        }
    }

    public void readEmployees(InputStream is) {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        employees = br.lines()
                .filter(line -> !line.trim().isEmpty())
                .map(this::create)
                .collect(Collectors.toList());
    }

    public Map<String, Set<Employee>> printEmployeesByLevels(OutputStream os, Set<String> levels) {
        Comparator<Employee> employeeComparator =
                Comparator.comparingDouble(Employee::calculateSalary).reversed()
                        .thenComparing(Employee::getLevel);

        return employees.stream()
                .filter(e -> levels.contains(e.getLevel()))
                .sorted(employeeComparator)
                .collect(Collectors.groupingBy(
                        Employee::getLevel,
                        TreeMap::new,
                        Collectors.toCollection(LinkedHashSet::new)
                ));
    }
}

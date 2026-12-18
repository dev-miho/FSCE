public abstract class Employee implements Comparable<Employee> {
    private final String id;
    private final String level;

    public Employee(String id, String level) {
        this.id = id;
        this.level = level;
    }

    public abstract double calculateSalary();

    public String getId() {
        return id;
    }

    public String getLevel() {
        return level;
    }

    @Override
    public int compareTo(Employee o) {
        int cmp = Double.compare(o.calculateSalary(), this.calculateSalary());
        if (cmp != 0) return cmp;
        return this.level.compareTo(o.level);
    }

    @Override
    public String toString() {
        return String.format("Employee ID: %s Level: %s Salary: %.2f", id, level, calculateSalary());
    }
}
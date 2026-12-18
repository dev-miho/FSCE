import java.util.List;

public class FreelanceEmployee extends Employee {
    private final List<Integer> points;
    private final double ticketRate;

    public FreelanceEmployee(String id, String level, List<Integer> points, double ticketRate) {
        super(id, level);
        this.points = points;
        this.ticketRate = ticketRate;
    }

    public List<Integer> getPoints() {
        return points;
    }

    @Override
    public double calculateSalary() {
        return points.stream().mapToInt(Integer::intValue).sum() * ticketRate;
    }

    @Override
    public String toString() {
        int ticketsCount = points.size();
        int totalPoints = points.stream().mapToInt(Integer::intValue).sum();
        return super.toString() + String.format(" Tickets count: %d Tickets points: %d", ticketsCount, totalPoints);
    }
}

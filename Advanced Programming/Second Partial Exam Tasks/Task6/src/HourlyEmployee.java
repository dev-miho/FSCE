public class HourlyEmployee extends Employee {
    private final double hours;
    private final double rateByHour;

    public HourlyEmployee(String id, String level, double hours, double rateByHour) {
        super(id, level);
        this.hours = hours;
        this.rateByHour = rateByHour;
    }

    public double getHours() {
        return hours;
    }

    public double getRateByHour() {
        return rateByHour;
    }

    public double getRegularHours() {
        return Math.min(40, hours);
    }

    public double getOvertimeHours() {
        return Math.max(0, hours - 40);
    }

    @Override
    public double calculateSalary() {
        return getRegularHours() * rateByHour + getOvertimeHours() * rateByHour * 1.5;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" Regular hours: %.2f Overtime hours: %.2f", getRegularHours(), getOvertimeHours());
    }
}
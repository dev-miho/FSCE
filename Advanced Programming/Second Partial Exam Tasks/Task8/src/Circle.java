public class Circle implements Shape {
    private final String userId;
    private double radius;

    public Circle(String userId, double radius) throws InvalidDimensionException {
        if (radius == 0) throw new InvalidDimensionException();
        this.userId = userId;
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public double perimeter() {
        return 2 * Math.PI * radius;
    }

    @Override
    public void scale(double coef) {
        this.radius *= coef;
    }

    @Override
    public String getUserId() {
        return userId;
    }

    @Override
    public String toString() {
        return String.format("Circle -> Radius: %.2f Area: %.2f Perimeter: %.2f", radius, area(), perimeter());
    }
}

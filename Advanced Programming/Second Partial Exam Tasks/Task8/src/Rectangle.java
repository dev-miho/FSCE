public class Rectangle implements Shape {
    private final String userId;
    private double width;
    private double height;

    public Rectangle(String userId, double width, double height) throws InvalidDimensionException {
        if (width == 0 || height == 0) throw new InvalidDimensionException();
        this.userId = userId;
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public double perimeter() {
        return 2 * (width + height);
    }

    @Override
    public void scale(double coef) {
        this.width *= coef;
        this.height *= coef;
    }

    @Override
    public String getUserId() {
        return userId;
    }

    @Override
    public String toString() {
        return String.format("Rectangle: -> Sides: %.2f, %.2f Area: %.2f Perimeter: %.2f", width, height, area(), perimeter());
    }
}
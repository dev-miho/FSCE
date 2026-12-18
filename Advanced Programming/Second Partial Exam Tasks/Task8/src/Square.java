public class Square implements Shape {
    private final String userId;
    private double side;

    public Square(String userId, double side) throws InvalidDimensionException {
        if (side == 0) throw new InvalidDimensionException();
        this.userId = userId;
        this.side = side;
    }

    @Override
    public double area() {
        return side * side;
    }

    @Override
    public double perimeter() {
        return 4 * side;
    }

    @Override
    public void scale(double coef) {
        this.side *= coef;
    }

    @Override
    public String getUserId() {
        return userId;
    }

    @Override
    public String toString() {
        return String.format("Square: -> Side: %.2f Area: %.2f Perimeter: %.2f", side, area(), perimeter());
    }
}
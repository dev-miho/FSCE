public interface Shape extends Comparable<Shape> {
    double area();
    double perimeter();
    void scale(double coef);

    String getUserId();

    @Override
    default int compareTo(Shape o){
        return Double.compare(this.area(), o.area());
    }


}

public class Book{
    private final String title;
    private final String category;
    private final double price;

    public Book(String title, String category, double price){
        this.title = title;
        this.category = category;
        this.price = price;
    }
    public String getCategory() {
        return category;
    }
    public double getPrice() {
        return price;
    }
    public String getTitle() {
        return title;
    }
    @Override
    public String toString() {
        return String.format("%s (%s) %.2f", title,category,price);
    }
}

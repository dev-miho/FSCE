public class Product {
    private final int discountPrice;
    private final int regularPrice;

    public Product(int discountPrice, int regularPrice) {
        this.discountPrice = discountPrice;
        this.regularPrice = regularPrice;
    }

    public int getDiscountPrice() {
        return discountPrice;
    }

    public int getRegularPrice() {
        return regularPrice;
    }

    public int discountPercent() {
        return (regularPrice - discountPrice) * 100 / regularPrice;
    }

    public int totalDiscount() {
        return regularPrice - discountPrice;
    }

    @Override
    public String toString() {
        return String.format("%2d%% %d/%d", discountPercent(), discountPrice, regularPrice);
    }
}
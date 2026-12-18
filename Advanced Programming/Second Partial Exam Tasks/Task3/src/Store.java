import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Store {
    private final String name;
    private final List<Product> products;

    public Store(String name, List<Product> products) {
        this.name = name;
        this.products = products;
    }

    public static Store create(String line) {
        String[] parts = line.trim().split("\\s+");
        String storeName = parts[0];
        List<Product> products = Arrays.stream(parts)
                .skip(1)
                .map(p -> {
                    String[] prices = p.split(":");
                    return new Product(Integer.parseInt(prices[0]), Integer.parseInt(prices[1]));
                })
                .collect(Collectors.toList());
        return new Store(storeName, products);
    }

    public String getName() {
        return name;
    }

    public List<Product> getProducts() {
        return products;
    }

    public double averageDiscount() {
        return products.stream()
                .mapToInt(Product::discountPercent)
                .average()
                .orElse(0.0);
    }

    public int totalDiscount() {
        return products.stream()
                .mapToInt(Product::totalDiscount)
                .sum();
    }

    @Override
    public String toString() {
        String productsStr = products.stream()
                .sorted(Comparator.comparingInt(Product::discountPercent)
                        .thenComparingInt(Product::totalDiscount)
                        .reversed())
                .map(Product::toString)
                .collect(Collectors.joining("\n"));

        return String.format("%s\nAverage discount: %.1f%%\nTotal discount: %d\n%s",
                name, averageDiscount(), totalDiscount(), productsStr);
    }
}
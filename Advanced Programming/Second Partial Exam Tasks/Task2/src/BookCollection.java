
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class BookCollection {
    private final List<Book> books;

    public BookCollection() {
        this.books = new ArrayList<>();
    }
    public void addBook(Book book) {
        books.add(book);
    }
    public void printByCategory(String category){
        books.stream()
                .filter(b ->b.getCategory().equals(category))
                .sorted(Comparator.comparing(Book::getTitle,String.CASE_INSENSITIVE_ORDER)
                        .thenComparingDouble(Book::getPrice)).forEach(System.out::println);
    }
    public List<Book> getCheapestN(int n){
        if(books.size() <n) return books;
        return books.stream().sorted(Comparator.comparingDouble(Book::getPrice).thenComparing(Book::getTitle))
                .limit(n).collect(Collectors.toList());

    }
}

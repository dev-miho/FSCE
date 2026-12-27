import java.util.*;
import java.util.stream.Collectors;


public class User {
    private final String name;
    private final List<Article> receivedArticles = new ArrayList<>();

    public User(String name) {
        this.name = name;
    }

    public void receiveArticle(Article article) {
        receivedArticles.add(article);
    }

    public List<Article> getSortedArticles() {
        return receivedArticles.stream()
                .sorted(Comparator.comparing(Article::getTimestamp))
                .collect(Collectors.toList());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(name, user.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
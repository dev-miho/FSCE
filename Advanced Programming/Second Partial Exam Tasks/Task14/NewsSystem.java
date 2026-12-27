import java.util.*;

public class NewsSystem {
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Set<User>> categorySubscribers = new HashMap<>();
    private final Map<String, Set<User>> authorSubscribers = new HashMap<>();

    public NewsSystem(List<String> categoryNames, List<String> authorNames) {
        categoryNames.forEach(category -> categorySubscribers.put(category, new HashSet<>()));
        authorNames.forEach(author -> authorSubscribers.put(author, new HashSet<>()));
    }

    public void addUser(String username) {
        users.putIfAbsent(username, new User(username));
    }

    public void subscribeUserToCategory(String username, String categoryName) {
        if (users.containsKey(username) && categorySubscribers.containsKey(categoryName))
            categorySubscribers.get(categoryName).add(users.get(username));
    }

    public void unsubscribeUserFromCategory(String username, String categoryName) {
        if (users.containsKey(username) && categorySubscribers.containsKey(categoryName))
            categorySubscribers.get(categoryName).remove(users.get(username));
    }

    public void subscribeUserToAuthor(String username, String authorName) {
        if (users.containsKey(username) && authorSubscribers.containsKey(authorName))
            authorSubscribers.get(authorName).add(users.get(username));
    }

    public void unsubscribeUserFromAuthor(String username, String authorName) {
        if (users.containsKey(username) && authorSubscribers.containsKey(authorName))
            authorSubscribers.get(authorName).remove(users.get(username));
    }

    public void publishArticle(Article article) {
        Set<User> recipients = new HashSet<>();

        Set<User> catSubs = categorySubscribers.get(article.getCategory());
        if (catSubs != null) {
            recipients.addAll(catSubs);
        }

        Set<User> authSubs = authorSubscribers.get(article.getAuthor());
        if (authSubs != null) {
            recipients.addAll(authSubs);
        }
        recipients.forEach(user -> user.receiveArticle(article));
    }

    public void printNewsForUser(String username) {
        User user = users.get(username);
        if (user == null) return;
        System.out.println("News for user: " + username);
        user.getSortedArticles().forEach(System.out::println);
    }
}
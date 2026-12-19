public class Event<T extends Comparable<T>> {
    private final String id;
    private final String category;
    private final T value;
    private final int score;

    public Event(String id, String category, T value, int score) {
        this.id = id;
        this.category = category;
        this.value = value;
        this.score = score;
    }

    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public T getValue() {
        return value;
    }

    public int getScore() {
        return score;
    }
}

import java.util.List;
import java.util.function.Predicate;

public class EventCounter<T extends Comparable<T>> extends Thread {
    private final List<Event<T>> events;
    private final Predicate<Event<T>> condition;
    private int count = 0;

    public EventCounter(List<Event<T>> events, Predicate<Event<T>> condition) {
        this.events = events;
        this.condition = condition;
    }

    @Override
    public void run() {
        count = (int) events.stream()
                .filter(condition)
                .count();
    }

    public int getCount() {
        return count;
    }
}
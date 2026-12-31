package repository;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

public class Repository<K, T> {
    private Map<K, T> items = new LinkedHashMap<>();
    private Function<T, K> function;

    public Repository(Function<T, K> function) {

        this.function = function;
    }

    public void add(T item) {
        K id = function.apply(item);
        if(items.putIfAbsent(id, item) != null) {
            throw new IllegalArgumentException("Duplicate ID: " + id);
        }
    }

    public T get(K id) {
        return items.get(id);
    }

    public List<T> findAll(Predicate<T> predicate) {
        return items.values().stream()
                .filter(predicate).toList();
    }

    public List<T> getSorted(Comparator<T> comparator) {
        return items.values().stream().sorted(comparator).toList();
    }

    public Map<K, T> getAll() {
        return Collections.unmodifiableMap(items);
    }

}

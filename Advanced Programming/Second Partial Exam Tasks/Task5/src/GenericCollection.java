import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

class GenericCollection<T extends Comparable<T> & IHasTimestamp> {
    private final Map<String, Set<T>> elements;

    public GenericCollection() {
        this.elements = new TreeMap<>();
    }

    public void addGenericItem(String category, T element) {
        elements.computeIfAbsent(category, k -> new TreeSet<T>(Comparator.reverseOrder())).add(element);
    }

    public Collection<T> findAllBetween(LocalDateTime from, LocalDateTime to) {
        return elements.values().stream()
                .flatMap(Collection::stream)
                .filter(e -> e.getTimestamp().compareTo(from) >= 0 && e.getTimestamp().compareTo(to) <= 0)
                .collect(Collectors.toCollection(() -> new TreeSet<T>(Comparator.reverseOrder())));
    }

    public Collection<T> itemsFromCategories(List<String> categories) {
        return categories.stream()
                .filter(elements::containsKey)
                .flatMap(category -> elements.get(category).stream())
                .collect(Collectors.toCollection(() -> new TreeSet<T>(Comparator.reverseOrder())));
    }

    public Map<String, Set<T>> byMonthAndDay() {
        return elements.values().stream()
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(
                        item -> String.format("%02d-%02d",
                                item.getTimestamp().getMonthValue(),
                                item.getTimestamp().getDayOfMonth()),
                        TreeMap::new,
                        Collectors.toCollection(() -> new TreeSet<T>(Comparator.reverseOrder()))
                ));
    }

    public Map<Integer, Long> countByYear() {
        return elements.values().stream()
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(
                        e -> e.getTimestamp().getYear(),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }
}
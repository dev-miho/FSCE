import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;

public class Canvas {
    private Set<Shape> shapes;

    public Canvas() {
        this.shapes = new TreeSet<>();
    }

    private boolean isValidId(String id) {
        return id != null && id.length() == 6 && id.chars().allMatch(Character::isLetterOrDigit);
    }

    public void readShapes(InputStream is) {
        Scanner sc = new Scanner(is);
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+");
            int type = Integer.parseInt(parts[0]);
            String id = parts[1];

            try {
                if (!isValidId(id)) {
                    throw new InvalidIDException(id);
                }

                if (type == 1) {
                    shapes.add(new Circle(id, Double.parseDouble(parts[2])));
                } else if (type == 2) {
                    shapes.add(new Square(id, Double.parseDouble(parts[2])));
                } else if (type == 3) {
                    shapes.add(new Rectangle(id, Double.parseDouble(parts[2]), Double.parseDouble(parts[3])));
                }
            } catch (InvalidIDException | InvalidDimensionException e) {
                System.out.println(e.getMessage());
            }
        }
    }
    public void scaleShapes (String userID, double coef){
        shapes.stream().filter(s->s.getUserId().equals(userID)).forEach(s->s.scale(coef));
    }
    public void printAllShapes (OutputStream os){
        PrintWriter pw = new PrintWriter(os);
        shapes.forEach(pw::println);
        pw.flush();
    }

    public void printByUserId(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);
        Map<String, List<Shape>> byUser = shapes.stream()
                .collect(Collectors.groupingBy(Shape::getUserId));

        byUser.entrySet().stream()
                .sorted(Comparator
                        .comparingInt((Map.Entry<String, List<Shape>> e) -> e.getValue().size())
                        .reversed()
                        .thenComparingDouble(e -> e.getValue().stream().mapToDouble(Shape::area).sum()))
                .forEach(entry -> {
                    pw.printf("Shapes of user: %s%n", entry.getKey());
                    entry.getValue().stream()
                            .sorted(Comparator.comparingDouble(Shape::perimeter))
                            .forEach(pw::println);
                });
        pw.flush();
    }

    public void statistics(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);
        DoubleSummaryStatistics stats = shapes.stream()
                .mapToDouble(Shape::area)
                .summaryStatistics();
        pw.printf("count: %d%n", stats.getCount());
        pw.printf("sum: %.2f%n", stats.getSum());
        pw.printf("min: %.2f%n", stats.getMin());
        pw.printf("average: %.2f%n", stats.getAverage());
        pw.printf("max: %.2f%n", stats.getMax());
        pw.flush();
    }

}
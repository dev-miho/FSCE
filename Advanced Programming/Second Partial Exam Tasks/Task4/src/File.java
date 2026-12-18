import java.time.LocalDateTime;

class File implements Comparable<File> {
    private final String name;
    private final int size;
    private final LocalDateTime createdAt;

    public File(String name, int size, LocalDateTime createdAt) {
        this.name = name;
        this.size = size;
        this.createdAt = createdAt;
    }

    public String getName() {
        return name;
    }

    public int getSize() {
        return size;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return String.format("%-10s %5dB %s", name, size, createdAt);
    }

    @Override
    public int compareTo(File other) {
        int res = this.createdAt.compareTo(other.createdAt);
        if (res != 0) return res;
        res = this.name.compareTo(other.name);
        if (res != 0) return res;
        return Integer.compare(this.size, other.size);
    }
}
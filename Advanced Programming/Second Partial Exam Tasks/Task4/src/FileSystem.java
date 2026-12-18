import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class FileSystem {
private Map<Character, Set<File>> folders;
    public FileSystem() {
        this.folders = new TreeMap<>();
    }
    public void addFile(char folder, String name, int size, LocalDateTime createdAt){
        folders.computeIfAbsent(folder,k-> new TreeSet<>()).add(new File(name,size,createdAt));
    }
    public List<File> findAllHiddenFilesWithSizeLessThen(int size){
        return folders.values().stream().
                flatMap(Set::stream)
                .filter(f -> f.getName().startsWith(".") && f.getSize()< size)
                .collect(Collectors.toCollection(ArrayList::new));
    }
    public int totalSizeOfFilesFromFolders(List<Character> folders){
        return  folders.stream()
                .filter(this.folders::containsKey)
                .flatMap(folder -> this.folders.get(folder).stream())
                .mapToInt(File::getSize)
                .sum();
    }
    public Map<Integer, Set<File>> byYear() {
        return folders.values().stream()
                .flatMap(Set::stream)
                .collect(Collectors.groupingBy(
                        file -> file.getCreatedAt().getYear(),
                        TreeMap::new,
                        Collectors.toCollection(TreeSet::new)
                ));
    }
    public Map<String, Long> sizeByMonthAndDay() {
        return folders.values().stream()
                .flatMap(Set::stream)
                .collect(Collectors.groupingBy(
                        file -> file.getCreatedAt().getMonth() + "-" + file.getCreatedAt().getDayOfMonth(),
                        TreeMap::new,
                        Collectors.summingLong(File::getSize)
                ));
    }
}

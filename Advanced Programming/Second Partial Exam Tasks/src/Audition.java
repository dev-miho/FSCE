
import java.util.*;
public class Audition {
    private final Map<String, Map<String, Participant>> participantsByCity;

    public Audition() {
        this.participantsByCity = new HashMap<>();
    }

    public void addParticpant(String city, String code, String name, int age) {
        participantsByCity
                .computeIfAbsent(city, k -> new HashMap<>())
                .putIfAbsent(code, new Participant(code, name, age));
    }

    public void listByCity(String city) {
        Map<String, Participant> cityParticipants = participantsByCity.get(city);
        if (cityParticipants == null) {
            return;
        }

        cityParticipants.values().stream()
                .sorted(Comparator.comparing(Participant::getName)
                        .thenComparingInt(Participant::getAge)
                        .thenComparing(Participant::getCode))
                .forEach(System.out::println);
    }
}

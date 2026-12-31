import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
public class Parking {
    private final Map<String,Car> cars;
    private final List<Car> history;
    private final int capacity;
    public Parking(int capacity) {
        this.capacity = capacity;
        this.cars = new LinkedHashMap<>();
        this.history = new ArrayList<>();
    }
    public void update(String registration, String spot, LocalDateTime timestamp, boolean entry) {
        String key = registration + "_" + spot;
        if (entry) {
            Car car = new Car(registration, spot);
            car.setStartTime(timestamp);
            cars.put(key, car);
        } else {
            Car car = cars.remove(key);
            car.setEndTime(timestamp);
            history.add(car);
        }
    }
    public void currentState(){
       System.out.printf("Capacity filled: %.2f%%\n",(double)cars.size()/capacity * 100);
       cars.values().stream()
               .sorted(Comparator.comparing(Car::getStartTime).reversed())
               .forEach(car -> System.out.printf("Registration number: %s Sport: %s Start timestamp: %s \n",car.getRegistration(),car.getSpot(),car.getStartTime()));
    }
    public void history(){
        history.stream()
                .sorted(Comparator.comparing(Car::totalDuration).reversed())
                .forEach(car -> System.out.printf("Registration number: %s Spot: %s Start timestamp: %s End timestamp: %s Duration in minutes: %d\n",
                        car.getRegistration(),car.getSpot(),car.getStartTime(),car.getEndTime(),car.totalDuration()));
    }
    public Map<String, Integer> carStatistics() {
        Map<String, Integer> stats = new TreeMap<>();

        for(Car car : history){
            stats.merge(car.getRegistration(), 1, Integer::sum);
        }

        for (Car car : cars.values()) {
            stats.merge(car.getRegistration(), 1, Integer::sum);
        }

        return stats;
    }
    public Map<String, Double> spotOccupancy(LocalDateTime start, LocalDateTime end) {
        Map<String, Double> occupancy = new TreeMap<>();
        long totalMinutes = DateUtil.durationBetween(start, end);

        if (totalMinutes <= 0) {
            return occupancy;
        }

        List<Car> allParking = new ArrayList<>(history);
        allParking.addAll(cars.values());

        for (Car car : allParking) {
            LocalDateTime carStart = car.getStartTime();
            LocalDateTime carEnd = car.getEndTime() != null ? car.getEndTime() : end;

            if (carStart.isAfter(start) && carStart.isBefore(end)) {
                LocalDateTime overlapEnd = carEnd.isBefore(end) ? carEnd : end;
                long overlapMinutes = DateUtil.durationBetween(carStart, overlapEnd);
                double percent = (overlapMinutes * 100.0) / totalMinutes;
                occupancy.merge(car.getSpot(), percent, Double::sum);
            } else {
                occupancy.putIfAbsent(car.getSpot(), 0.0);
            }
        }

        return occupancy;
    }

}

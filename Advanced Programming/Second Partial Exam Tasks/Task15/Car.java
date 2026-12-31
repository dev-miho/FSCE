
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
public class Car {
    private final String registration;
    private final String spot;
    private LocalDateTime startTime;
    private LocalDateTime endTime;


    public Car(String registration,String spot){
        this.registration = registration;
        this.spot = spot;
    }
    public String getRegistration() {
        return registration;
    }
    public String getSpot() {
        return spot;
    }
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    public LocalDateTime getStartTime() {
        return startTime;
    }
    public LocalDateTime getEndTime() {
        return endTime;
    }
    public long totalDuration(){
        return DateUtil.durationBetween(startTime,endTime);
    }
}

import java.util.concurrent.Callable;

public class SubmitNumberTask implements Callable<String>{
    private final StatisticsService service;
    private final int number;

    public SubmitNumberTask(StatisticsService service,int number){
        this.service= service;
        this.number = number;
    }
    @Override
    public String call() throws Exception {
        int total = service.addNumber(number);
        return String.format("NUMBER %d ADDED. Total numbers: %d",number,total);
    }

}

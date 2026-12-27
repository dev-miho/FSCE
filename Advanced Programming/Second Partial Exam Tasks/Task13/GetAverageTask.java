import java.util.concurrent.Callable;



public class GetAverageTask implements Callable<String>{
    private final StatisticsService service;
    public GetAverageTask(StatisticsService service){
        this.service = service;
    }
    @Override
    public String call() throws Exception {
        return String.format("AVERAGE: %.2f",service.getAverage());
    }}



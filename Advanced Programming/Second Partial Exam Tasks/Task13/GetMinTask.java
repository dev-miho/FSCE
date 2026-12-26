import java.util.concurrent.Callable;

public class GetMinTask implements Callable<String> {
   private final StatisticsService service;
   public GetMinTask(StatisticsService service){
       this.service = service;
   }
   @Override
   public String call() throws Exception {
       return String.format("MIN: %.2f",(double)service.getMin());
   }

}

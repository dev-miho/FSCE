import java.util.concurrent.Callable;

public class GetMaxTask implements Callable<String> {
   private final StatisticsService service;
   public GetMaxTask(StatisticsService service){
       this.service = service;
   }
   @Override
   public String call() throws Exception {
       return String.format("MAX: %.2f",(double)service.getMax());
   }

}

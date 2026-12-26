import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
public class ConcurrentService {

	public static  List<Future<String>> submitAll(int numThreds,List<Callable<String>> tasks){

	    ExecutorService executor = Executors.newFixedThreadPool(numThreds);
		List<Future<String>> futures = new ArrayList<>();
		try{
		    for(Callable<String> task : tasks){
				futures.add(executor.submit(task));
			}
		}finally{
		executor.shutdown();
		}
		return futures;

	}
}

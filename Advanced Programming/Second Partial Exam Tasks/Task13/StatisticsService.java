import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class StatisticsService{
    private final List<Integer> numbers = new ArrayList<Integer>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();


    public int addNumber(int number){
        lock.writeLock().lock();
        try{
            numbers.add(number);
            return numbers.size();
        }finally{
            lock.writeLock().unlock();
        }
    }
    public double getAverage(){
        lock.readLock().lock();
        try{
        return numbers.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        }finally{
            lock.readLock().unlock();
        }
    }
    public double getMin(){
        lock.readLock().lock();
        try{
        return (double)numbers.stream().mapToInt(Integer::intValue).min().orElse(0);
        }finally{
            lock.readLock().unlock();
        }

    }
    public double getMax(){
        lock.readLock().lock();
        try{
        return (double)numbers.stream().mapToInt(Integer::intValue).max().orElse(0);
        }finally{
            lock.readLock().unlock();
        }
    }

    public int getCount() {
        lock.readLock().lock();
        try {
            return numbers.size();
        } finally {
            lock.readLock().unlock();
        }
    }
}

import java.util.concurrent.locks.ReentrantLock;

public class EventStats<T extends Comparable<T>> {
    private final ReentrantLock lock = new ReentrantLock();
    private int total = 0;
    private int critical = 0;
    private Event<T> maxEvent = null;

    public void record(Event<T> e) {
        lock.lock();
        try {
            total++;
            if (e.getScore() >= 60) {
                critical++;
            }
            if (maxEvent == null) {
                maxEvent = e;
            } else {
                int cmp = e.getValue().compareTo(maxEvent.getValue());
                if (cmp > 0 || (cmp == 0 && e.getId().compareTo(maxEvent.getId()) < 0)) {
                    maxEvent = e;
                }
            }
        } finally {
            lock.unlock();
        }
    }

    public int getTotal() {
        lock.lock();
        try {
            return total;
        } finally {
            lock.unlock();
        }
    }

    public int getCritical() {
        lock.lock();
        try {
            return critical;
        } finally {
            lock.unlock();
        }
    }

    public Event<T> getMaxEvent() {
        lock.lock();
        try {
            return maxEvent;
        } finally {
            lock.unlock();
        }
    }
}
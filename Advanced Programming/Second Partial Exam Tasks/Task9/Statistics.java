import java.util.concurrent.locks.ReentrantLock;

public class Statistics {

    private int total = 0;

    private int passed = 0;

    private String bestStudent = null;

    private int bestPoints = 0;
    private final ReentrantLock lock = new ReentrantLock();



    public void record(Submission s) {
        lock.lock();
        try {
            total++;

            if (s.getPoints() >= 50) {
                passed++;
            }

            if (bestStudent == null || s.getPoints() > bestPoints
                    || (s.getPoints() == bestPoints
                    && s.getStudentId().compareTo(bestStudent) < 0)) {
                bestStudent = s.getStudentId();
                bestPoints = s.getPoints();

            }
        }finally {
            lock.unlock();
        }
    }



    public int getTotal() {
        lock.lock();
        try {
            return total;
        }finally {
            lock.unlock();
        }
    }

    public int getPassed() {
        lock.lock();
        try {
            return passed;
        }finally {
            lock.unlock();
        }
    }

    public String getBestStudent() {
        lock.lock();
        try {
            return bestStudent;
        }finally {
            lock.unlock();
        }
    }

    public int getBestPoints() {
        lock.lock();
        try{
        return bestPoints;}
        finally {
            lock.unlock();
        }
    }

}
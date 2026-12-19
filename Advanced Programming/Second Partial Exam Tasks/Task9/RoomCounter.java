import java.util.List;

public class RoomCounter extends Thread {
    private final List<Submission> submissions;
    private int passed = 0;

    public RoomCounter(List<Submission> submissions) {
        this.submissions = submissions;
    }

    @Override
    public void run() {

        passed  =  (int)submissions.stream()
        .filter(s -> s.getPoints()>=50).count();
    }

    public int getPassed() {
        return passed;
    }

}
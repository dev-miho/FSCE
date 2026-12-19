public class Submission {
    private final String studentId;
    private final String task;
    private final int points;

    public Submission(String studentId, String task, int points) {
        this.studentId = studentId;
        this.task = task;
        this.points = points;
    }

    public String getStudentId() { return studentId; }
    public String getTask() { return task; }
    public int getPoints() { return points; }

    @Override
    public String toString() {
        return "(" + studentId + ", " + points + ")";
    }
}
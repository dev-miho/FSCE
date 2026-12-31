
public class Application {
    private final int id;
    private final String index;
    private final String faculty;
    private final  FIELD field;
    private final int passedCourses;
    private final int totalCourses;
    private int monthlyIncome;
    private int familyMembers;
    private boolean specialSonditions;
    private boolean completed;
    private double averageGrade;
    private boolean isSpecialCategory;
    private boolean isHighAverageCategory;

    public Application(int id, String index, String faculty, FIELD field, int passedCourses, int totalCourses) {
        this.id = id;
        this.index = index;
        this.faculty = faculty;
        this.field = field;
        this.passedCourses = passedCourses;
        this.totalCourses = totalCourses;
        completed = false;
        isHighAverageCategory = false;
        isSpecialCategory = false;
    }

    public int getId() {
        return id;
    }

    public String getIndex() {
        return index;
    }

    public String getFaculty() {
        return faculty;
    }

    public FIELD getField() {
        return field;
    }

    public int getPassedCourses() {
        return passedCourses;
    }

    public int getTotalCourses() {
        return totalCourses;
    }

    public int getMonthlyIncome() {
        return monthlyIncome;
    }

    public int getFamilyMembers() {
        return familyMembers;
    }

    public void setSocialStatus(int familyMembers, int monthlyIncome, boolean specialSonditions) {
        this.familyMembers = familyMembers;
        this.monthlyIncome = monthlyIncome;
        this.specialSonditions = specialSonditions;
        this.isSpecialCategory = true;
    }
    public double getPassedPercentage(){
        return (double)passedCourses/totalCourses;
    }
    public boolean isCompleted() {
        return completed;
    }
    public void setHighAverageCategory(double averageGrade) {
        this.averageGrade = averageGrade;
        this.isHighAverageCategory = true;
    }
    public void Complete(){
        completed = true;
    }

}

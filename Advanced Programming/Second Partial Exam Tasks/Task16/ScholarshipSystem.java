import javax.naming.OperationNotSupportedException;
import java.util.*;
import java.util.stream.Collectors;
public class ScholarshipSystem {

    private final Map<FIELD, Double> minAveragePerField = new HashMap<>();
    private final Map<FIELD, Double> minPercentagePassedPerField= new HashMap<>();
    private final Map<Integer,Application> applications = new HashMap<>();

    public ScholarshipSystem(Map<FIELD, Double> minAveragePerField, Map<FIELD, Double> minPercentagePassedPerField) {
        //TODO
        this.minAveragePerField.putAll(minAveragePerField);
        this.minPercentagePassedPerField.putAll(minPercentagePassedPerField);
    }

    public void startApplication(int id, String idNumber, String faculty, FIELD field, int passedCourses, int totalCourses) {
        //TODO
        applications.putIfAbsent(id,new Application(id,idNumber,faculty,field,passedCourses,totalCourses));
    }

    public void selectSocialStatusCriterion(int id, int monthlyIncome, int familyMembers, boolean specialConditions)
    throws CriterionNotAllowedException, OperationNotAllowedException {
        //TODO
        Application application = applications.get(id);
        if (application.isCompleted()) throw new OperationNotAllowedException("Application already completed!");
        if((double)monthlyIncome/familyMembers<=30000.0 && application.getPassedPercentage()>=0.8){
            application.setSocialStatus(monthlyIncome,familyMembers,specialConditions);
        }else{
            throw new CriterionNotAllowedException("CriterionNotAllowedException");
        }
    }

    public void markAsHighAverageCategory(int id, double averageGrade) {
        //TODO
        Application application = applications.get(id);
        if (application.isCompleted()) throw new OperationNotAllowedException("Application already completed!");
        double minAvg = minAveragePerField.get(application.getField());
        double minPercentage= minPercentagePassedPerField.get(application.getField());
        if(averageGrade < minAvg || minPercentage > application.getPassedPercentage()){
            throw new CriterionNotAllowedException("CriterionNotAllowedException");
        }
        application.setHighAverageCategory(averageGrade);
    }

    public void submitApplication(int id) {
        //TODO
        applications.get(id).Complete();
    }

    public void rankListPerFields(Map<FIELD, Integer> map) {
        //TODO

    }

    public void rankList(int n) {
        //TODO
    }

    public Map<FIELD, Double> statsPerField(Map<FIELD, Integer> map) {
        return new HashMap<>();
    }
}

package models;

import repository.Repository;

import java.util.LinkedHashSet;
import java.util.Set;

public class Courier {
    private final String id;
    private final Set<String> supportedTags = new LinkedHashSet<>();
    private  final double maxWeight;
    private double currentLoad = 0;
    private double rating;
    private final Set<TimeInterval> timeIntervals = new LinkedHashSet<>();
    private final Repository<String, Order> orders = new Repository<>(Order::getOrderId);


    public Courier(String id, Set<String> supportedTags, double maxWeight, double  rating) {
        this.id = id;
        this.supportedTags.addAll(supportedTags);
        this.maxWeight = maxWeight;

        this.rating = rating;
    }

    public Set<String> getSupportedTags() {
        return supportedTags;
    }

    public String getId() {
        return id;
    }

    public double getMaxWeight() {
        return maxWeight;
    }

    public double getCurrentLoad() {
        return currentLoad;
    }

    public double getRating() {
        return rating;
    }

    public Set<TimeInterval> getTimeIntervals() {
        return timeIntervals;
    }

    public String getCourierId() {
        return id;
    }
    public double getAvailableWeight(){
        return maxWeight - currentLoad;
    }
    public void addLoad(double newLoad) {
        this.currentLoad +=newLoad;
    }
    public void addOrder(Order order) {
        orders.add(order);
    }
    public void addTimeInterval(TimeInterval timeInterval) {
        timeIntervals.add(timeInterval);
    }
}

package models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Order {
    private final String id;
    private final String zone;
    private final Set<String> requiredTags = new LinkedHashSet<>();
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final double weight;
    private boolean express;

    public Order(String id, String zone, Set<String> requiredTags, LocalDateTime start, LocalDateTime end, double weight, boolean express) {
        this.id = id;
        this.zone = zone;
        this.requiredTags.addAll(requiredTags);
        this.start = start;
        this.end = end;
        this.weight = weight;
        this.express = express;
    }

    public Set<String> getRequiredTags() {
        return requiredTags;
    }
    public boolean isExpress() {
        return express;
    }



    public String getZone() {
        return zone;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public double getWeight() {
        return weight;
    }

    public String getOrderId() {
        return id;
    }
}

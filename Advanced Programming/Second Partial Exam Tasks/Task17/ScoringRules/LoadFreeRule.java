package ScoringRules;

import models.Courier;
import models.Order;

public class LoadFreeRule implements ScoringRule {
    @Override
    public double score(Courier c, Order o) {
        return c.getMaxWeight() - c.getCurrentLoad();
    }
}

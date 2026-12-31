package ScoringRules;

import models.Courier;
import models.Order;

public interface ScoringRule {
    double score(Courier c, Order o);
}

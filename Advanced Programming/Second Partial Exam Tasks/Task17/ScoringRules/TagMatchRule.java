package ScoringRules;

import models.Courier;
import models.Order;

public class TagMatchRule implements ScoringRule {
    @Override
    public double score(Courier c, Order o) {
        return c.getSupportedTags().stream()
                .filter(tag -> o.getRequiredTags().stream().anyMatch(rTag -> rTag.equals(tag)))
                .count() * 100.0 / c.getSupportedTags().size();
    }
}

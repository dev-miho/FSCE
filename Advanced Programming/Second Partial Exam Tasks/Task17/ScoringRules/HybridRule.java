package ScoringRules;

import models.Courier;
import models.Order;

public class HybridRule implements ScoringRule {
    private final ScoringRule tagRule = new TagMatchRule();
    private final ScoringRule loadRule = new LoadFreeRule();

    @Override
    public double score(Courier c, Order o) {
       return  0.6 * tagRule.score(c, o) + 0.4  * loadRule.score(c, o);
    }
}

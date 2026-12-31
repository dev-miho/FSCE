package ScoringRules;

import models.Courier;
import models.Order;

public class RatingBoostDecorator extends RuleDecorator{
    public RatingBoostDecorator(ScoringRule wrapped){
        super(wrapped);
    }

    @Override
    public double score(Courier c, Order o) {
        return  wrapped.score(c, o) + c.getRating() * 5.0;
    }
}

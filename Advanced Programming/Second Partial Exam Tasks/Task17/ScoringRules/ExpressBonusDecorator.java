package ScoringRules;

import models.Courier;
import models.Order;

public class ExpressBonusDecorator extends RuleDecorator{
    public ExpressBonusDecorator(ScoringRule wrapped) {
        super(wrapped);
    }

    @Override
    public double score(Courier c, Order o) {
        return o.isExpress() ? wrapped.score(c, o)  + 15.0 : wrapped.score(c, o);
    }
}

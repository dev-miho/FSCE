package ScoringRules;

import models.Courier;
import models.Order;
import models.TimeInterval;

public class OverlapPenaltyDecorator extends RuleDecorator {
    public OverlapPenaltyDecorator(ScoringRule wrapped){
        super(wrapped);
    }

    @Override
    public double score(Courier c, Order o) {
        if(c.getTimeIntervals().stream().anyMatch(t -> t.overlaps(new TimeInterval(o.getStart(), o.getEnd())))){
            return wrapped.score(c, o) - 25.0;
        }
        return wrapped.score(c, o);
    }
}

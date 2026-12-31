package ScoringRules;

public abstract class RuleDecorator implements ScoringRule {
    protected final ScoringRule wrapped;

    protected RuleDecorator(ScoringRule wrapped) {
        this.wrapped = wrapped;
    }
}

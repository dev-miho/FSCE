package ScoringRules;

public class RuleFactory {
    public static ScoringRule parse(String ruleConfig){
        String [] parts = ruleConfig.split("\\+");
        ScoringRule rule = switch (parts[0].trim()){
            case "TAG_MATCH" -> new TagMatchRule();
            case "LOAD_FREE" -> new LoadFreeRule();
            case "HYBRID" -> new HybridRule();
            default -> throw new IllegalArgumentException("Unknown rule: " + parts[0]);
        };
        for(int i = 1; i < parts.length; i++){
            rule = switch (parts[i].trim()){
                case "EXPRESS_BONUS"-> new ExpressBonusDecorator(rule);
                case "RATING_BOOST"-> new RatingBoostDecorator(rule);
                case "OVERLAP_PENALTY"-> new OverlapPenaltyDecorator(rule);
                default -> throw new IllegalArgumentException("Unknown rule: " + parts[i]);
            };
        }
        return rule;
    }
}

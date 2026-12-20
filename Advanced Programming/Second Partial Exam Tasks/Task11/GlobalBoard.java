import java.util.Map;
import java.util.TreeMap;

public class GlobalBoard<P extends Comparable<P>> {
    private int totalMatches = 0;
    private int totalWins = 0;
    private final Map<P, Integer> winsPerPlayer = new TreeMap<>();

    public synchronized void record(MatchResult<P> match) {
        totalMatches++;
        if (match.isWin()) {
            totalWins++;
            winsPerPlayer.merge(match.getPlayer(), 1, Integer::sum);
        }
    }

    public synchronized int getTotalMatches() {
        return totalMatches;
    }

    public synchronized int getTotalWins() {
        return totalWins;
    }

    public synchronized Map<P, Integer> getWinsPerPlayer() {
        return new TreeMap<>(winsPerPlayer);
    }
}

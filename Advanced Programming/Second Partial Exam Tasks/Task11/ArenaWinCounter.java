import java.util.List;

public class ArenaWinCounter<P extends Comparable<P>> extends Thread {
    private final List<MatchResult<P>> matches;
    private final String gameMode;
    private int count;

    public ArenaWinCounter(List<MatchResult<P>> matches, String gameMode) {
        this.matches = matches;
        this.gameMode = gameMode;
        this.count = 0;
    }

    @Override
    public void run() {
        count = (int) matches.stream()
            .filter(r -> r.getGameMode().equals(gameMode) && r.isWin())
            .count();
    }

    public int getCount() {
        return count;
    }
}

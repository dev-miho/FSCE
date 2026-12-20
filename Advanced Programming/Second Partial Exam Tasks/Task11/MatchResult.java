public class MatchResult<P extends Comparable<P>> {
    private final P player;
    private final String gameMode;
    private final int points;
    private final int durationSec;

    public MatchResult(P player, String gameMode, int points, int durationSec) {
        this.player = player;
        this.gameMode = gameMode;
        this.points = points;
        this.durationSec = durationSec;
    }

    public P getPlayer() {
        return player;
    }

    public String getGameMode() {
        return gameMode;
    }

    public int getPoints() {
        return points;
    }

    public int getDurationSec() {
        return durationSec;
    }

    public boolean isWin() {
        return points >= TournamentSystem.getWin();
    }

    @Override
    public String toString() {
        return "(" + player + ", " + gameMode + ", " + points + "pts, " + durationSec + "s)";
    }
}

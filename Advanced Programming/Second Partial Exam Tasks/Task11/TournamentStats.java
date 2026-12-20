import java.util.concurrent.locks.ReentrantLock;

public class TournamentStats<P extends Comparable<P>> {
    private int totalMatches = 0;
    private int totalWins = 0;
    private P bestPlayer = null;
    private int bestPoints = 0;
    private int bestDuration = 0;
    private final ReentrantLock lock = new ReentrantLock();

    public void update(MatchResult<P> match) {
        lock.lock();
        try {
            totalMatches++;
            if (match.isWin()) {
                totalWins++;
            }
            if (isBetter(match)) {
                bestPlayer = match.getPlayer();
                bestPoints = match.getPoints();
                bestDuration = match.getDurationSec();
            }
        } finally {
            lock.unlock();
        }
    }

    private boolean isBetter(MatchResult<P> match) {
        if (bestPlayer == null) return true;
        if (match.getPoints() != bestPoints) return match.getPoints() > bestPoints;
        if (match.getDurationSec() != bestDuration) return match.getDurationSec() < bestDuration;
        return match.getPlayer().compareTo(bestPlayer) < 0;
    }

    public int getTotalMatches() {
        lock.lock();
        try {
            return totalMatches;
        } finally {
            lock.unlock();
        }
    }

    public int getTotalWins() {
        lock.lock();
        try {
            return totalWins;
        } finally {
            lock.unlock();
        }
    }

    public P getBestPlayer() {
        lock.lock();
        try {
            return bestPlayer;
        } finally {
            lock.unlock();
        }
    }

    public int getBestPoints() {
        lock.lock();
        try {
            return bestPoints;
        } finally {
            lock.unlock();
        }
    }

    public int getBestDuration() {
        lock.lock();
        try {
            return bestDuration;
        } finally {
            lock.unlock();
        }
    }
}

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

public class MainTournament {
    public static void main(String[] args) throws Exception {
        TournamentSystem<String> ts = new TournamentSystem<>();

        // Арена A1
        ts.addMatch("ARENA-1", new MatchResult<>("P01", "SOLO",   350, 180));
        ts.addMatch("ARENA-1", new MatchResult<>("P01", "SOLO",   400, 210)); // подобар SOLO
        ts.addMatch("ARENA-1", new MatchResult<>("P02", "SOLO",   400, 150)); // исти поени, пократок меч
        ts.addMatch("ARENA-1", new MatchResult<>("P02", "DUO",    180, 300)); // пораз (<200)

        // Арена A2
        ts.addMatch("ARENA-2", new MatchResult<>("P03", "RANKED", 450, 240));
        ts.addMatch("ARENA-2", new MatchResult<>("P03", "SOLO",   220, 190));
        ts.addMatch("ARENA-2", new MatchResult<>("P01", "DUO",    310, 200));

        // Арена A3 (без победи)
        ts.addMatch("ARENA-3", new MatchResult<>("P04", "RANKED", 120, 400));

        // ===== Дел А =====
        System.out.println("1. topWins (SOLO, limit 2):");
        System.out.println(ts.topWins("SOLO", 2));

        System.out.println("\n2. bestTotalPointsByPlayer:");
        System.out.println(ts.bestTotalPointsByPlayer());

        System.out.println("\n3. winnersByArena:");
        System.out.println(ts.winnersByArena());

        System.out.println("\n4. countWinsConcurrently (SOLO):");
        System.out.println(ts.countWinsConcurrently("SOLO"));

        System.out.println("\n5. bestPointsByPlayerConcurrently (SOLO):");
        System.out.println(ts.bestPointsByPlayerConcurrently("SOLO"));

        System.out.println("\n6. totalMatchesByMode (3 threads):");
        System.out.println(ts.totalMatchesByMode(3));
        System.out.println("6b. totalMatchesByMode (15 threads > total):");
        System.out.println(ts.totalMatchesByMode(15));

        System.out.println("\n7. updateGlobalBoard:");
        GlobalBoard<String> board = new GlobalBoard<>();
        ts.updateGlobalBoard(board);
        System.out.println("totalMatches=" + board.getTotalMatches()
                + ", totalWins=" + board.getTotalWins()
                + ", winsPerPlayer=" + board.getWinsPerPlayer());

        // ===== Дел Б =====
        System.out.println("\n8. winRateByArena:");
        ts.winRateByArena().forEach(
                (arena, rate) -> System.out.printf(Locale.US, "%s: %.2f%n", arena, rate)
        );

        System.out.println("\n9. collectTournamentStats (4 threads):");
        TournamentStats<String> stats = ts.collectTournamentStats(4);
        System.out.println("totalMatches=" + stats.getTotalMatches()
                + ", totalWins=" + stats.getTotalWins()
                + ", bestPlayer=" + stats.getBestPlayer()
                + " (" + stats.getBestPoints() + " pts, "
                + stats.getBestDuration() + " sec)");

        System.out.println("\n10. mvpByMode (3 threads):");
        System.out.println(ts.mvpByMode(3));
    }
}

package main;
import java.io.IOException;
import java.util.List;

public class PlayerStats {
    private final int wins;
    private final int losses;
    private final int draws;

    public PlayerStats(int wins, int losses, int draws) {
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
    }
    public int wins() { return wins; }
    public int losses() { return losses; }
    public int draws() { return draws; }
// Calculate player statistics using saved match results
    public static PlayerStats load(String user) throws IOException {
        List<String> lines = MatchHistory.read(user);
        return new PlayerStats(MatchHistory.wins(lines), MatchHistory.losses(lines), MatchHistory.count(lines, "DRAW")); 
    }
    // Return the total number of completed matches
    public int games() { return wins + losses + draws; }
    // Calculate the win percentage and avoid division by zero
    public double winRate() { if (games() == 0) return 0;
        return 100.0 * wins / games(); }
}

package main;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public final class Leaderboard {

    private Leaderboard() {
    }

    // Represents one player's leaderboard statistics
    public static final class Entry {

        public final String username;
        public final int wins;
        public final int losses;
        public final int draws;
        public final int rankingPoints;

        public Entry(String username, int wins, int losses) {
            this(username,wins,losses,0,);
        }
        // Store the statistics and ranking points for one player
        public Entry(String username,int wins,int losses,int draws) {
            this(username,wins,losses,draws,0);
        }
        public Entry(String username,int wins, int losses,int draws,int rankingPoints) {
            this.rankingPoints = rankingPoints;
            this.draws = draws;
            this.username = username;
            this.wins = wins;
            this.losses = losses;
        }

        // Total number of completed matches
        public int games() {
            return wins + losses + draws;
        }

        // Calculate the player's win percentage
        public double winRate() {
            return games() == 0
                ? 0
                : 100.0 * wins / games();
        }
    }

    // Read player records and calculate rankings
    public static List<Entry> topPlayers() throws IOException {
        List<Entry> entries = new ArrayList<>();
        for(String username : MatchHistory.players()) {
            PlayerStats stats = PlayerStats.load(username);
            entries.add(new Entry(username,stats.wins(),stats.losses(),stats.draws(), RankingSystem.load(username)));
        }

        // Sort by ranking points, then wins, win rate, and username
        Collections.sort(entries, new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                int order = Integer.compare(b.rankingPoints, a.rankingPoints);
                if (order != 0) return order;
                order = Integer.compare(b.wins,a.wins);
                if (order != 0) return order;
                order = Double.compare(b.winRate(), a.winRate());
                if(order != 0) return order;
                return a.username.compareToIgnoreCase(b.username);
            }
        });
        return entries;
    }        
}

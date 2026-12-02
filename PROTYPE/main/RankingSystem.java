package main;
import java.io.IOException;import java.util.List;

public final class RankingSystem {
    private RankingSystem() {}
    // Minimum ranking points required for each rank
    private static final int[] MIN = {0,500,1000,1500,2000,2500,3000,4000};
    private static final String[] TIERS = {"Bronze","Silver","Gold","Platinum","Diamond","Master","Grandmaster","Legend"};
    // Calculate ranking points from match history
    public static int points(List<String> records) {
        int rp=0;
        for(String record:records) {
            String result=record.substring(record.lastIndexOf('\t')+1);

            if(result.equals("WIN")) {
                rp += 25;
            } else if (result.equals("LOSS")) {
                rp -= 15;
            }
            if (rp < 0) rp = 0;
        }
        return rp;
    }
    // Load ranking points for the given player
    public static int load(String user) throws IOException { return points(MatchHistory.read(user)); }
    // Find the highest rank reached by player
    public static int index(int rp) { int i=0; while(i+1<MIN.length && rp>=MIN[i+1]) i++; return i; }
    public static int minimum(int index) { return MIN[index]; }
    public static String tierName(int index) { return TIERS[index]; }
    public static String tier(int rp) { return TIERS[index(rp)]; }
    // Show many how many points are needed to reach the next rank
    public static String next(int rp) { int i=index(rp); return i+1==MIN.length ? "Highest tier reached" : (MIN[i+1]-rp)+" RP to "+TIERS[i+1]; }
}
package main;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Locale;
import java.util.List;

public class PlayerProfile {
    private String username;
    private PlayerStats stats;
    private int rankingPoints;
    private List<Achievements.Milestone> achievements;
    // Reuse existing account records instead of calculating new statistics
    public void load(String accountName) throws IOException {
        username = accountName;
        stats=PlayerStats.load(username);
        rankingPoints=RankingSystem.load(username);
        achievements=Achievements.load(username);
    }
    // Return the rank name based on ranking points
    public String rank() { return RankingSystem.tier(rankingPoints); }
    // Draw text using requested position, size, and color
    private void text(Graphics graphics,String message,int x,int y,int size,Color color) {
        graphics.setFont(new Font("SansSerif",Font.PLAIN,size));
        graphics.setColor(color); graphics.drawString(message,x,y);
    }
    // Display the avatar, rank, statistics, and achievements
    public void draw(Graphics graphics,int x,BufferedImage avatar) {
        Color gold=new Color(235,198,113), textColor=new Color(225,240,255);

        graphics.drawImage(avatar,x+70,170,260,260,null);
        String name = username;
        if (username.length() > 32) {
            name = username.substring(0, 29) + "...";
        }
        text(graphics,name,x+390,205,34,textColor);
        text(graphics,rank().toUpperCase(Locale.ROOT)+" RANK",x+390,245,25,gold);
        // Display each statistic next to its label
        String[] labels={"Matches Played","Victories","Defeats","Draws","Win Rate","Ranking Points"};
        String[] values={""+stats.games(),""+stats.wins(),""+stats.losses(),""+stats.draws(),String.format(Locale.US,"%.1f%%",stats.winRate()),""+rankingPoints};
        for(int i=0;i<labels.length;i++) {
            text(graphics,labels[i],x+390,285+i*29,21,textColor);
            text(graphics,values[i],x+820,285+i*29,21,gold);
        }
        graphics.setColor(new Color(49,100,155)); graphics.drawLine(x+35,515,x+1025,515);
        text(graphics,"ACHIEVEMENTS",x+45,550,24,gold);
        // Show unlocked achievements in gold and locked ones in blue
        for(int i=0;i<achievements.size();i++) {
            Achievements.Milestone milestone=achievements.get(i);
            int achievementX=x+45+i*250;
            Color achievementColor = new Color(150,185,220);
            String symbol = "◇";
            String progress = Math.min(milestone.progress(), milestone.target()) + " / " + milestone.target();
            if (milestone.unlocked()) {
                achievementColor = gold;
                symbol ="★";
                progress = "Unlocked";
            }
            text(graphics,symbol,achievementX,590,28,achievementColor);
            text(graphics,milestone.name(),achievementX,620,18,achievementColor);
            text(graphics,progress,achievementX,645,17,achievementColor);
            
        }
    }


}
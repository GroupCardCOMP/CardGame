package gamestates;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.io.IOException;
import main.*;
import utilz.LoadSave;

public class Options {
    private final BufferedImage background = LoadSave.GetSpriteAtlas("res/options_background.png");
    private String page = "Options";
    private boolean fromMainMenu;
    private java.util.List<String> rows = java.util.List.of();
    private int offset;
    private final PlayerProfile profile = new PlayerProfile();
    private final AvatarSelection avatars = new AvatarSelection();
    private final BufferedImage[] avatarImages = new BufferedImage[AvatarData.FILES.length];
    private int equipped;
    private String profileUser, profileRank = "";
    private String avatarError;
    // Load avatar pictures once when Options is created
    public Options() {
        for (int i = 0; i < avatarImages.length; i++) {
            avatarImages[i] = AvatarData.image(i);
        }
    }
    private Rectangle profileButton() { return new Rectangle(Game.GAME_WIDTH-310,25,280,78); }
    private Rectangle changeAvatar() { return new Rectangle(cx()-465,445,270,58); }
    private Rectangle saveAvatar() { return new Rectangle(cx()+15,741,300,62); }
    private Rectangle cancelAvatar() { return new Rectangle(cx()-315,741,300,62); }

    //Reload the saved avatar when the account changes
    private void refreshProfile() {
        String currentUser = UserAccounts.getCurrentUser();
        if (Objects.equals(currentUser, profileUser)) {
            return;
        }
        profileUser = currentUser;
        equipped = 0;
        profileRank = "";
        if (currentUser != null) {
            try {
                equipped = AvatarData.load(currentUser);
                profileRank = RankingSystem.tier(RankingSystem.load(currentUser));
            }catch (IOException | IllegalArgumentException ex) {
                profileRank = "Unavailable";
            }
        }
    }

    // Draw the small clickable account summary in upper right corner
    public void drawProfileButton(Graphics graphics) {
        refreshProfile();
        if (profileUser == null) {
            return;
        }
        Rectangle bounds = profileButton();
        panel(graphics, bounds.x, bounds.y, bounds.width, bounds.height);
        graphics.drawImage(avatarImages[equipped], bounds.x+8, bounds.y+8, 62, 62, null);
        String name = profileUser;
        if(profileUser.length() > 15) {
            name = profileUser.substring(0, 12) + "...";
        }
        label(graphics, name, bounds.x+82, bounds.y+32, 20, INK, true);
        label(graphics, profileRank+" Rank", bounds.x+82, bounds.y+58, 17, MUTED, false);
    }
    // Reuse the same profile screen when the main menu opens it
    public boolean openFromMainMenu(Point mousePosition) {
        if(UserAccounts.getCurrentUser() == null || !profileButton().contains(mousePosition)) {
            return false;
        }
        fromMainMenu = true;
        open("Player Profile");
        Gamestate.state = Gamestate.OPTIONS;
        return true;
    }

    // Return to the menu that opened the profile
    private void closeProfile() {
        page = "Options";
        profileUser = null;
        if(fromMainMenu) {
            fromMainMenu = false;
            Gamestate.state = Gamestate.MENU;
        }
    }
    private String user, error;
    private PlayerStats stats;
    private int rp;
    private java.util.List<Leaderboard.Entry> leaders = java.util.List.of();
    private java.util.List<Achievements.Milestone> milestones = java.util.List.of();
    private static final int PAGE = 8;
    private static final Color INK=new Color(225,240,255), MUTED=new Color(150,185,220), BLUE=new Color(80,160,230), GREEN=new Color(112,224,164), RED=new Color(255,145,150);
    private static final Color[] RANK={
        new Color(204,145,100),new Color(190,205,225),new Color(245,200,85),new Color(90,220,190),new Color(100,175,255),new Color(195,135,255),new Color(255,125,125),new Color(255,215,110)
    };
        private static final BufferedImage[] rankImages = {
        LoadSave.GetSpriteAtlas("res/ranks/bronze.jpg"),
        LoadSave.GetSpriteAtlas("res/ranks/silver.jpg"),
        LoadSave.GetSpriteAtlas("res/ranks/gold.jpg"),
        LoadSave.GetSpriteAtlas("res/ranks/platinum.jpg"),
        LoadSave.GetSpriteAtlas("res/ranks/diamond.jpg"),
        LoadSave.GetSpriteAtlas("res/ranks/master.jpg"),
        LoadSave.GetSpriteAtlas("res/ranks/grandmaster.jpg"),
        LoadSave.GetSpriteAtlas("res/ranks/legend.jpg")
    };
    private int cx() { return Game.GAME_WIDTH/2; }
    private int count() { return page.equals("Leaderboard")?leaders.size():rows.size(); }
    private int tier() { return RankingSystem.index(rp); }
    private final String[] choices = {
        "Match History", "Leaderboard", "Player Statistics", "Achievements", "Ranking", "Back to Main Menu"
    };
    private static final BufferedImage[] skins = {
        LoadSave.GetSpriteAtlas("res/options_button.png"),
        LoadSave.GetSpriteAtlas("res/options_button_hover.png"),
        LoadSave.GetSpriteAtlas("res/options_button_pressed.png")
    };
    private Point mouse = new Point(-1,-1);
    private boolean pressed;
    public void move(MouseEvent e) { mouse=e.getPoint(); }
    public void press(MouseEvent e) {
        move(e);
        pressed=true;
    }
    public void clearMouse() {
        mouse=new Point(-1,-1);
        pressed=false;
    }
    private Rectangle button(int i) { return new Rectangle(cx()-190,145+i*83,380,66); }
    private Rectangle back() { return new Rectangle(cx()-150,Game.GAME_HEIGHT-155,300,62); }
    private Rectangle previous() { return new Rectangle(cx()-440,Game.GAME_HEIGHT-155,220,62); }
    private Rectangle next() { return new Rectangle(cx()+220,Game.GAME_HEIGHT-155,220,62); }
    private void panel(Graphics g,int x,int y,int w,int h){
        g.setColor(new Color(8,24,51,245));
        g.fillRoundRect(x,y,w,h,18,18);
        g.setColor(new Color(49,100,155));
        g.drawRoundRect(x,y,w,h,18,18);
    }
    private void label(Graphics g,String text,int x,int y,int size,Color color,boolean bold) {
        g.setFont(new Font("SansSerif",bold?Font.BOLD:Font.PLAIN,size));
        g.setColor(color);
        g.drawString(text,x,y);
    }
    private void mid(Graphics g,String text,int x,int y,int size,Color color,boolean bold) {
        g.setFont(new Font("SansSerif",bold?Font.BOLD:Font.PLAIN,size));
        g.setColor(color);
        g.drawString(text,x-g.getFontMetrics().stringWidth(text)/2,y);
    }
    private void bar(Graphics g,int x,int y,int w,double fraction,Color c) {
        g.setColor(new Color(35,59,89));
        g.fillRoundRect(x,y,w,12,12,12);
        g.setColor(c);
        g.fillRoundRect(x,y,(int)(w*Math.max(0,Math.min(1,fraction))),12,12,12);
    }
    // Draw the current options page
    public void draw(Graphics g) {
        Graphics2D gg=(Graphics2D)g.create();
        gg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        gg.drawImage(background,0,0,Game.GAME_WIDTH,Game.GAME_HEIGHT,null);
        gg.setFont(new Font("Serif",Font.BOLD,48));
        gg.setColor(INK);
        center(gg,page,100);
        gg.setColor(BLUE);
        gg.drawLine(cx()-180,115,cx()+180,115);
        if(page.equals("Options")){
            for(int i=0;i<choices.length;i++)
                drawButton(gg,button(i),choices[i]);
            drawProfileButton(gg);
        }
        else if(page.equals("Choose Your Avatar")) {
            avatars.draw(gg,avatarImages);
            drawButton(gg,cancelAvatar(),"Cancel");
            drawButton(gg,saveAvatar(),"Save Avatar");
            if (avatarError != null) {
                mid(gg,avatarError,cx(),710,20,RED,true);
            }
        }
        else if(page.equals("Player Profile")) {
            int x=cx()-530;
            panel(gg,x,140,1060,540);
            if (error != null) {
                mid(gg,error,cx(),300,24,RED,true);
            } else { 
                profile.draw(gg,x,avatarImages[equipped]);
                drawButton(gg,changeAvatar(),"Change Avatar");
            }
            if (fromMainMenu) {
                drawButton(gg, back(), "Back to Main Menu");
            } else {
                drawButton(gg, back(), "Back to Options");
            }
        }
        else {
            int x=cx()-530;
            panel(gg,x,140,1060,540);
            if(error!=null)mid(gg,error,cx(),300,24,RED,true);
            else switch(page){
                case "Match History": history(gg,x);
                break;
                case "Leaderboard": leaderboard(gg,x);
                break;
                case "Player Statistics": statistics(gg,x);
                break;
                case "Achievements": achievements(gg,x);
                break;
                case "Ranking": ranking(gg,x);
                break;

            }
            drawButton(gg,back(),"Back to Options");
            if(offset>0)drawButton(gg,previous(),"Previous");
            if(offset+PAGE<count())drawButton(gg,next(),"Next");
        }
        gg.dispose();

    }
    private void row(Graphics g,int x,int y,int w,int i){
        g.setColor(i%2==0?new Color(18,40,73):new Color(12,32,60));
        g.fillRoundRect(x,y,w,46,8,8);
    }
    // Display saved matches, newest first
    // Draw the match history page
    private void history(Graphics g,int x) {
        label(g,"PLAYER  /  "+user,x+28,178,20,MUTED,true);
        String[] heads={
            "MATCH","DATE","TIME (LOCAL)","RESULT"
        };
        int[] pos={
            30,190,490,800
        };
        for(int i=0;i<4;i++)label(g,heads[i],x+pos[i],221,19,BLUE,true);
        for(int i=offset;i<Math.min(count(),offset+PAGE);i++){
            int y=236+(i-offset)*49;
            row(g,x+18,y,1024,i);
            String[] p=rows.get(i).split("\\t",2);
            String result=p[p.length-1];
            String date="—",time="—";
            try{
                java.time.ZonedDateTime t = java.time.Instant.parse(p[0]).atZone(java.time.ZoneId.systemDefault());
                date=t.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy",Locale.US));
                time=t.format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a",Locale.US));
            }
            catch(Exception ignored){
            } label(g, "#"+(count()-i),x+30,y+30,21,INK,false);
            label(g,date,x+190,y+30,21,INK,false);
            label(g,time,x+490,y+30,21,INK,false);
            label(g,result,x+800,y+30,21,result.equals("WIN")?GREEN:result.equals("LOSS")?RED:MUTED,true);
        }
        footer(g);
    }
    private void footer(Graphics g){
        mid(g,count()==0?"No completed matches yet":"Page "+(offset/PAGE+1)+" of "+((count()+PAGE-1)/PAGE),cx(),657,19,MUTED,false);
    }
    //Draw the sorted player records.
    // Draw the leaderboard page
    private void leaderboard(Graphics g,int x){
        label(g,"LOCAL PLAYER RANKINGS  /  SORTED BY RP",x+28,178,20,MUTED,true);
        String[] h={
            "#","PLAYER","W","L","D","WIN %","TIER","RP"
        };
        int[] p={
            30,95,390,465,535,605,745,940
        };
        for(int j=0;j<h.length;j++)label(g,h[j],x+p[j],221,18,BLUE,true);
        for(int i=offset;i<Math.min(count(),offset+PAGE);i++){
            Leaderboard.Entry e=leaders.get(i);
            int y=236+(i-offset)*49;
            row(g,x+18,y,1024,i);
            String[] v={
                ""+(i+1),e.username,""+e.wins,""+e.losses,""+e.draws,String.format(Locale.US,"%.1f%%",e.winRate()),RankingSystem.tier(e.rankingPoints),""+e.rankingPoints
            };
            for(int j=0;j<v.length;j++){
                String text=v[j];
                if(j==1 && text.length()>21)text=text.substring(0,20)+"…";
                Color c=j==2?GREEN:j==3?RED:j==6?RANK[RankingSystem.index(e.rankingPoints)]:INK;
                label(g,text,x+p[j],y+30,20,c,j==0||j==6);
            }
        }
        footer(g);
    }
    // Draw the statistics page
    private void statistics(Graphics g,int x){
        mid(g,user,cx(),185,26,INK,true);
        String[] names={
            "MATCHES","WINS","LOSSES","DRAWS","WIN RATE","RANKING POINTS"
        };
        String[] values={
            ""+stats.games(),""+stats.wins(),""+stats.losses(),""+stats.draws(),String.format(Locale.US,"%.1f%%",stats.winRate()),""+rp
        };
        for(int i=0;i<6;i++){
            int xx=x+35+(i%3)*335, yy=210+(i/3)*145;
            panel(g,xx,yy,320,125);
            mid(g,names[i],xx+160,yy+35,19,MUTED,true);
            mid(g,values[i],xx+160,yy+90,40,i==1?GREEN:i==2?RED:INK,true);
        }
        mid(g,RankingSystem.tier(rp)+"  •  "+RankingSystem.next(rp),cx(),540,26,RANK[tier()],true);
        bar(g,x+180,580,700,stats.winRate()/100,GREEN);
        mid(g,"Win rate across all completed matches",cx(),625,19,MUTED,false);
    }
    // Draw the achievements page
    private void achievements(Graphics g,int x){
        int i=0;
        for(Achievements.Milestone m:milestones){
            int y=165+i++*120;
            row(g,x+25,y,1010,0);
            panel(g,x+25,y,1010,105);
            Color c=m.unlocked()?GREEN:MUTED;
            label(g,m.unlocked()?"★":"◇",x+45,y+48,36,c,true);
            label(g,m.name(),x+105,y+35,24,INK,true);
            label(g,m.description(),x+105,y+65,19,MUTED,false);
            label(g,m.unlocked()?"UNLOCKED":"IN PROGRESS",x+785,y+35,18,c,true);
            bar(g,x+530,y+65,330,(double)m.progress()/m.target(),c);
            label(g,Math.min(m.progress(),m.target())+" / "+m.target(),x+875,y+76,18,c,true);
            
        }
    }
    // Draw the ranking page
    private void ranking(Graphics g,int x){
        int t=tier();
        Color c=RANK[t];
        mid(g,user,cx(),180,23,MUTED,true);
        //Draw the current ranking image
        g.drawImage(rankImages[t], cx()-75,185,150,150,null);
        mid(g,RankingSystem.tierName(t).toUpperCase(Locale.ROOT),cx(),370,36,c,true);
        mid(g,rp+" RP",cx(),410,30,INK,true);
        bar(g,x+180,435,700,t==7?1:(double)(rp-RankingSystem.minimum(t))/(RankingSystem.minimum(t+1)-RankingSystem.minimum(t)),c);
        mid(g,RankingSystem.next(rp),cx(),480,22,MUTED,false);
        mid(g,"WIN +25 RP    LOSS  -15 RP    DRAW 0 RP",cx(),525,21,INK,true);
        for(int i=0;i<8;i++){
            int xx0=x+70+(i%4)*260, y=570+(i/4)*48;
            label(g,RankingSystem.tierName(i)+"  "+RankingSystem.minimum(i),xx0,y,19,RANK[i],i==t);
        }
    }
    static void center(Graphics g,String s,int y) {
        g.drawString(s,(Game.GAME_WIDTH-g.getFontMetrics().stringWidth(s))/2,y);
    }
    private void drawButton(Graphics g,Rectangle r,String s) {
        int state = 0;
        if (r.contains(mouse)) {
            state = 1;
            if(pressed) state = 2;
        } paintButton(g,r,s,state);
    }
    static void paintButton(Graphics g,Rectangle r,String s) { paintButton(g,r,s,0); }
    private static void paintButton(Graphics g,Rectangle r,String s,int state) {
        g.drawImage(skins[state],r.x,r.y,r.width,r.height,null);
        int size=30;
        g.setFont(new Font("Serif",Font.BOLD,size));
        while(g.getFontMetrics().stringWidth(s)>r.width*0.73 && size>12) g.setFont(new Font("Serif",Font.BOLD,--size));
        FontMetrics fm=g.getFontMetrics();
        int x=r.x+(r.width-fm.stringWidth(s))/2;
        int y=r.y+(r.height-fm.getHeight())/2+fm.getAscent();
        g.setColor(new Color(0,8,25));
        g.drawString(s,x+2,y+2);
        g.setColor(new Color(230,245,255));
        g.drawString(s,x,y);
    }
    //Check which button contains the mouse position
    // Handle mouse clicks on Options page
    public void click(MouseEvent e) {
        pressed=false;
        move(e);
        //Cancel leaves the save avatar unchanged. Save writes the new choice
        if(page.equals("Choose Your Avatar")) {
            if(cancelAvatar().contains(mouse)) {
                page = "Player Profile";
            } else if (saveAvatar().contains(mouse)) {
                try {
                    AvatarData.save(user,avatars.selected());
                    equipped = avatars.selected();
                    page = "Player Profile";
                } catch (IOException | IllegalArgumentException ex) {
                    avatarError = "Unable to save avatar.";
                }
            } else {
                avatars.click(mouse);
            }
            return;
        }
        // Navigate between the profile and avatar selection screens
        if(page.equals("Player Profile")) {
            if(back().contains(mouse)) {
                closeProfile();
            } else if (error == null && changeAvatar().contains(mouse)) {
                avatars.open(equipped);
                avatarError = null;
                page = "Choose Your Avatar";
            }
            return;
        }
        if (page.equals("Options")) {
            if (UserAccounts.getCurrentUser() != null && profileButton().contains(mouse)) {
                fromMainMenu = false;
                open("Player Profile");
                return;
            }
            for(int i=0;i<choices.length;i++) if(button(i).contains(e.getPoint())) {
                if(i==choices.length-1) Gamestate.state=Gamestate.MENU;
                else open(choices[i]);
                return;
            }
        } else if(back().contains(e.getPoint())) page="Options";
        else if(previous().contains(e.getPoint())) offset=Math.max(0,offset-PAGE);
        else if(next().contains(e.getPoint()) && offset+PAGE<count()) offset+=PAGE;
    }
    // Handle the escape key
    public void escape() {
        if(page.equals("Options")) Gamestate.state=Gamestate.MENU;
        else if(page.equals("Choose Your Avatar")) page="Player Profile";
        else if(page.equals("Player Profile")) { closeProfile(); }
        else { page="Options"; profileUser=null; }
    }
    // Load account data when the player selects a screen
    // Open the selected options page
    private void open(String name) {
        page=name;
        offset=0;
        error=null;
        rows=java.util.List.of();
        leaders=java.util.List.of();
        milestones=java.util.List.of();
        user=UserAccounts.getCurrentUser();
        try{
            switch(name){
                case "Player Profile":
                    profile.load(user);
                    equipped = AvatarData.load(user);
                    profileRank = profile.rank();
                    break;
                case "Match History":ArrayList<String> data=new ArrayList<>(MatchHistory.read(user));
                Collections.reverse(data);
                rows=java.util.List.copyOf(data);
                break;
                case "Leaderboard":leaders=Leaderboard.topPlayers();
                break;
                case "Player Statistics":stats=PlayerStats.load(user);
                rp=RankingSystem.load(user);
                break;
                case "Ranking":rp=RankingSystem.load(user);
                break;
                case "Achievements":milestones=Achievements.load(user);
                break;
            }
        }
        catch(IOException | IllegalArgumentException ex) {
            error="Unable to load account records. ";
        }
    }

    

}

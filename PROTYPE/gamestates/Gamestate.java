package gamestates;

public enum Gamestate {

    PLAYING, MENU, OPTIONS, QUIT, LOGIN, STORE, COLLECTION, TRADE, NEW_ACCOUNT, FORGOT_PASSWORD, TRADESERVER, GAMEOVER;

    public static volatile Gamestate state = LOGIN;

}

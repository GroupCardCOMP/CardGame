package inputs;

import gamestates.Gamestate;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import main.GamePanel;


public class MouseInputs implements MouseListener, MouseMotionListener {
    private GamePanel gamePanel;

    public MouseInputs(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
       e = gamePanel.toGameCoordinates(e);
       switch (Gamestate.state) {
        case MENU:
            gamePanel.getGame().getMenu().mouseClicked(e);
            break;
        default:
            break;
       }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        e = gamePanel.toGameCoordinates(e);
        switch (Gamestate.state) {
            case OPTIONS: gamePanel.getGame().getOptions().press(e);
                break;
            case LOGIN:
                gamePanel.getGame().getLogin().mousePressed(e);
                break;
            case MENU:
                gamePanel.getGame().getMenu().mousePressed(e);
                break;
            case COLLECTION:
                gamePanel.getGame().getCollection().mousePressed(e);
                break;
            case PLAYING:
                gamePanel.getGame().getPlaying().mousePressed(e);
                break;
            case GAMEOVER:
                gamePanel.getGame().getGameOver().mousePressed(e);
                break;
            case TRADE:
                gamePanel.getGame().getTrading().mousePressed(e);
                break;
            case STORE:
                gamePanel.getGame().getStore().mousePressed(e);
            default:
                break;
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        e = gamePanel.toGameCoordinates(e);
        switch (Gamestate.state) {
            case OPTIONS: gamePanel.getGame().getOptions().click(e);
                break;
            case LOGIN:
                gamePanel.getGame().getLogin().mouseReleased(e);
                break;
            case MENU:
                gamePanel.getGame().getMenu().mouseReleased(e);
                break;
            case COLLECTION:
                gamePanel.getGame().getCollection().mouseReleased(e);
                break;
            case PLAYING:
                gamePanel.getGame().getPlaying().mouseReleased(e);
                break;
            case GAMEOVER:
                gamePanel.getGame().getGameOver().mouseReleased(e);
                break;
            case TRADE:
                gamePanel.getGame().getTrading().mouseReleased(e);
                break;
            case STORE:
                gamePanel.getGame().getStore().mouseReleased(e);
            default:
                break;
        }
        
    }
    

    @Override
    public void mouseEntered(MouseEvent e) {
        // Handle mouse enter events
    }

    @Override
    public void mouseExited(MouseEvent e) {
        // Handle mouse exit events
        gamePanel.getGame().getOptions().clearMouse();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        // Handle mouse drag events
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        e = gamePanel.toGameCoordinates(e);
        switch (Gamestate.state) {
            case OPTIONS: gamePanel.getGame().getOptions().move(e);
                break;
            case LOGIN:
                gamePanel.getGame().getLogin().mouseMoved(e);
                break;
            case MENU:
                gamePanel.getGame().getMenu().mouseMoved(e);
                break;
            case COLLECTION:
                gamePanel.getGame().getCollection().mouseMoved(e);
                break;
            case PLAYING:
                gamePanel.getGame().getPlaying().mouseMoved(e);
                break;
            case GAMEOVER:
                gamePanel.getGame().getGameOver().mouseMoved(e);
                break;
            case TRADE:
                gamePanel.getGame().getTrading().mouseMoved(e);
                break;
            case STORE:
                gamePanel.getGame().getStore().mouseMoved(e);
            default:
                break;
        }
    }

}

package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;

import inputs.Keyboardinputs;
import inputs.MouseInputs;
import static main.Game.GAME_HEIGHT;
import static main.Game.GAME_WIDTH;

public class GamePanel extends JPanel{
    private Game game;

    private MouseInputs mouseInputs;


    public GamePanel(Game game) {
        this.game = game;

        mouseInputs = new MouseInputs(this);
        setPanelSize();
        setFocusable(true);
        addMouseListener(mouseInputs);
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) { 
                requestFocusInWindow();
            }
        });
        addMouseMotionListener(mouseInputs);
        addKeyListener(new Keyboardinputs(this));

    }
    
    private void setPanelSize(){
        Dimension dim = new Dimension(GAME_WIDTH, GAME_HEIGHT);
        setPreferredSize(dim);
        setBackground(Color.white);
    }


    public void updateGame() {

    }

    
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        double scale = getRenderScale();
        double offsetX = getRenderOffsetX(scale);
        double offsetY = getRenderOffsetY(scale);

        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.translate(offsetX, offsetY);
            g2d.scale(scale, scale);
            game.render(g2d);
        } finally {
            g2d.dispose();
        }
    }

    public MouseEvent toGameCoordinates(MouseEvent event) {
        double scale = getRenderScale();
        if (scale <= 0) {
            return event;
        }

        int x = (int) Math.floor((event.getX() - getRenderOffsetX(scale)) / scale);
        int y = (int) Math.floor((event.getY() - getRenderOffsetY(scale)) / scale);

        return new MouseEvent(
                event.getComponent(),
                event.getID(),
                event.getWhen(),
                event.getModifiersEx(),
                x,
                y,
                event.getClickCount(),
                event.isPopupTrigger(),
                event.getButton());
    }

    private double getRenderScale() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return 0;
        }
        return Math.min(getWidth() / (double) GAME_WIDTH, getHeight() / (double) GAME_HEIGHT);
    }

    private double getRenderOffsetX(double scale) {
        return (getWidth() - GAME_WIDTH * scale) / 2;
    }

    private double getRenderOffsetY(double scale) {
        return (getHeight() - GAME_HEIGHT * scale) / 2;
    }

    public Game getGame() {
        return game;
    }
    
}

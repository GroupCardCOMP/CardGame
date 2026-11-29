package ui;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import utilz.CardImages;
import static utilz.Constants.UI.Buttons.B_HEIGHTS;
import static utilz.Constants.UI.Buttons.B_WIDTHS;


public class DisplayCollection {
    private int xPos, yPos, rowIndex, index;
    private int xOffsetCenter = B_WIDTHS / 2;
    private BufferedImage[] imgs;
    private boolean mouseOver, mousePressed;
    private Rectangle bounds;
    private CardImages a = new CardImages();

    public DisplayCollection(int xPos, int yPos, int rowIndex) {
        this.xPos = xPos;
        this.yPos = yPos;
        this.rowIndex = rowIndex;
        loadImgs();
        initBounds();
    }

    private void initBounds() {
        bounds = new Rectangle(xPos - xOffsetCenter, yPos, B_WIDTHS, B_HEIGHTS);
    }

    private void loadImgs() {
        this.imgs = new BufferedImage[21]; 
        //get all card images
        BufferedImage temp = CardImages.GetSpriteAtlas(20);   
        imgs[20]= temp;
        for (int i = 0; i < 20; i++) {
            temp = CardImages.GetSpriteAtlas(i);
            imgs[i] = temp;
        }

    }

    public void draw(Graphics g, int i) {
        g.drawImage(imgs[i], xPos - xOffsetCenter, yPos,  B_WIDTHS, 150, null);
    }

    public void update() {
        // Update the button state if needed
        index = 0;
        if (mouseOver) {
            index = 1;
        }
        if (mousePressed) {
            index = 2;
        }
    }

    public boolean isMouseOver() {
        return mouseOver;
    }
    public void setMouseOver(boolean mouseOver) {
        this.mouseOver = mouseOver;
    }

    public boolean isMousePressed() {
        return mousePressed; 
    }

    public void setMousePressed(boolean mousePressed) {
        this.mousePressed = mousePressed;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public void resetBools() {
        mouseOver = false;
        mousePressed = false;
    }

}

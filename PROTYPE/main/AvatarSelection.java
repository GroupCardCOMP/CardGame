package main;

import java.awt.*;
import java.awt.image.BufferedImage;

// Picture only avatar grid
public class AvatarSelection {
    private int selected;

    // Start with the player's currently saved avatar
    public void open(int current) { selected = current; }
    // Return the index of currently selected avatar
    public int selected() { return selected; }

    //Arrange six pictures in two rows and three columns
    public Rectangle tile(int index) {
        int column = index % 3;
        int row = index / 3;
        int x = Game.GAME_WIDTH / 2 - 255 + column * 175;
        int y = 240 + row * 175;
        return new Rectangle(x,y, 160, 160);
    }

    // Update avatar when a picture is clicked
    public void click(Point mousePosition) {
        for (int i = 0; i < AvatarData.FILES.length; i++) {
            if (tile(i).contains(mousePosition)) {
                selected = i;
            }
        }
    }
    // Draw the avatar frid and highlight the selected picture
    public void draw(Graphics graphics, BufferedImage[] images) {
        for (int i = 0; i < images.length; i++) {
            Rectangle bounds = tile(i);
            // Gold border indicates the selected picture
            if (i == selected) {
                graphics.setColor(new Color(235, 198, 113));
            } else {
                graphics.setColor(new Color(75, 100, 135));
            }
            graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            graphics.drawImage(images[i], bounds.x + 4, bounds.y + 4, 
                bounds.width - 8, bounds.height - 8, null);
        }
    }
}
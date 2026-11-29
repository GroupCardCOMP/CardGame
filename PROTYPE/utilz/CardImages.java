package utilz;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

public class CardImages {
    public static final String[] num = {"res/0.png", "res/1.png","res/2.png", "res/3.png",
    "res/4.png","res/5.png","res/6.png", "res/7.png","res/8.png","res/9.png","res/10.png",
    "res/11.png","res/12.png","res/13.png","res/14.png","res/15.png","res/16.png","res/17.png",
    "res/18.png","res/19.png","res/back_of_card.png"};

    public CardImages () {
        String[] files = this.num;
    }
    
    public static BufferedImage GetSpriteAtlas(int fileIndex) {
        BufferedImage img = null;
        String filename = num[fileIndex];
        InputStream is = CardImages.class.getResourceAsStream("/"+filename);
        try {
            img = ImageIO.read(is);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return img;
    }


}
package main;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.Locale;import javax.imageio.ImageIO;

// List the avatar image filenames available to players
public class AvatarData {
    public static final String[] FILES = {
        "sorcerer.jpg",
        "vampire.jpg",
        "valkyrie.jpg",
        "knight.jpg",
        "archer.jpg",
        "darkelf.jpg"
    };
    // Each account has its own text file
    private static Path file(String user) {
        if(user == null || !user.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid username");
        }
        return Paths.get(System.getProperty("user.home"), "CardGameUsers","avatars", user.toLowerCase(Locale.ROOT)+".txt"); 
    }
    // Find the saved filename in the list, or use the first avatar.
    public static int load(String user) throws IOException {
        Path path = file(user);
        if (Files.exists(path)) {
            String saved = Files.readString(path).trim();
            for (int i=0; i < FILES.length; i++) {
                if (FILES[i].equals(saved)) {
                    return i;
                }
            }
        }
        return 0;
    }
    // Save only the filename, not the image itself
    public static void save(String user, int index) throws IOException {
        Path path = file(user);
        Files.createDirectories(path.getParent());
        Files.writeString(path, FILES[index]);
    }
    // Load the avatar from the game resources
    public static BufferedImage image(int index) {
        try (InputStream imageStream = AvatarData.class.getResourceAsStream("/res/avatars/"+FILES[index])) {
            if (imageStream == null) {
                return null;
            }
            return ImageIO.read(imageStream);
        } catch (IOException ex) {
            return null;
        }
    }
}
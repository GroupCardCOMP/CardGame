
package sound;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Music {
    private Clip clip;

    public synchronized void playMusic() {
        if (clip != null) return;

        try {
            URL url = Music.class.getResource("/res/background_music.wav");

            if (url == null) {
                for (String path : new String[] {
                        "PROTYPE/res/background_music.wav",
                        "res/background_music.wav" }) {

                    File file = new File(path);

                    if (file.isFile()) {
                        url = file.toURI().toURL();
                        break;
                    }
                }
            }

            if (url == null)
                throw new IOException("background_music.wav not found");

            try (AudioInputStream audio = AudioSystem.getAudioInputStream(url)) {
                clip = AudioSystem.getClip();
                clip.open(audio);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }

        } catch (Exception e) {
            stopMusic();
            System.err.println("Unable to play background music: " + e.getMessage());
        }
    }

    public synchronized void stopMusic() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }
}

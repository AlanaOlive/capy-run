package control;
import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Sound {

    private Clip clip;

    // Carrega o arquivo de áudio da pasta resources
    public void setFile(String path) {
        try {
            URL soundURL = getClass().getResource(path);
            if (soundURL != null) {
                AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL);
                clip = AudioSystem.getClip();
                clip.open(ais);
            } else {
                System.out.println("Arquivo de áudio não encontrado: " + path);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Toca a música uma única vez
    public void play() {
        if (clip != null) {
            clip.start();
        }
    }

    // Coloca a música em repetição (ideal para som de fundo)
    public void loop() {
        if (clip != null) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    // Para a música
    public void stop() {
        if (clip != null) {
            clip.stop();
        }
    }
}
package control;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Chunk {
    public int y;
    public BufferedImage image;
    public int type; // 0 = Reta, 1 = Curva Direita, 2 = Curva Esquerda

    public Chunk(int y, BufferedImage image, int type) {
        this.y = y;
        this.image = image;
        this.type = type;
    }

    // O X é sempre 0 porque o cenário preenche a tela toda de um lado ao outro
    public void draw(Graphics2D g2, int screenWidth, int screenHeight) {
        g2.drawImage(image, 0, y, screenWidth, screenHeight, null);
    }
}
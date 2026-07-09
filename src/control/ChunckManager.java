package control;

import model.Capi;
import view.GamePanel;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import javax.imageio.ImageIO;


public class ChunckManager {
    GamePanel gp;
    public ArrayList<Chunk> activeChunks;

    public BufferedImage straightImg;
    BufferedImage curveLeftImg;
    BufferedImage curveRightImg;
    BufferedImage obstacleImg;

    // Velocidade de descida do cenário (Quanto maior, mais rápido o jogo)
    public int speed = 12;

    public ChunckManager(GamePanel gp) {
        this.gp = gp;
        activeChunks = new ArrayList<>();
        loadChunkImages();

        // INICIALIZAÇÃO DA ESTEIRA:
        // Bloco 1: Começa no Y = 0 (Preenche a tela atual)
        activeChunks.add(new Chunk(0, straightImg, 0));

        // Bloco 2: Começa no Y = -1080 (Fica escondido exatamente acima do Bloco 1)
        activeChunks.add(new Chunk(-gp.screenHeight, straightImg, 0));
    }

    private void loadChunkImages() {
        try {
            straightImg = ImageIO.read(getClass().getResourceAsStream("/view/scenarios/scenes/Linha reta.png"));
            curveRightImg = ImageIO.read(getClass().getResourceAsStream("/view/scenarios/scenes/Direita.png"));
            curveLeftImg = ImageIO.read(getClass().getResourceAsStream("/view/scenarios/scenes/Esquerda.png"));
            obstacleImg = ImageIO.read(getClass().getResourceAsStream("/view/scenarios/scenes/Obstaculo.png"));
        } catch (IOException e) {
            System.out.println("Erro ao carregar as imagens do cenário!");
            e.printStackTrace();
        }
    }

    public void update() {
        for (int i = 0; i < activeChunks.size(); i++) {
            Chunk chunk = activeChunks.get(i);
            chunk.y += speed;
        }
        if (activeChunks.get(0).y >= gp.screenHeight) {
            activeChunks.remove(0);
            spawnNextChunk();
        }
        if (activeChunks.get(0).type == 0) {
            gp.capi.resetToCenter();
        }
    }

    private void spawnNextChunk() {
        // Pega a posição Y exata do último bloco da fila
        int topChunkY = activeChunks.get(activeChunks.size() - 1).y;

        // CORREÇÃO 1: Pegar o TIPO do último bloco, e não a posição Y
        int topChunkType = activeChunks.get(activeChunks.size() - 1).type;

        BufferedImage nextImg;
        int nextType;

        if (topChunkType == 1 || topChunkType == 2 || topChunkType == 3) {
            nextImg = straightImg;
            nextType = 0;
        } else {
            Random rand = new Random();
            int chance = rand.nextInt(100); // Sorteia de 0 a 99

            if (chance < 50) {
                // 0 a 49 (50% de chance de ser Reta)
                nextImg = straightImg;
                nextType = 0;
            } else if (chance < 70) {
                // 50 a 69 (20% de chance de ser Obstáculo)
                nextImg = obstacleImg;
                nextType = 3;
            } else if (chance < 85) {
                // 70 a 84 (15% de chance de ser Curva Direita)
                nextImg = curveRightImg;
                nextType = 1;
            } else {
                // 85 a 99 (15% de chance de ser Curva Esquerda)
                nextImg = curveLeftImg;
                nextType = 2;
            }
        }

        activeChunks.add(new Chunk(topChunkY - gp.screenHeight, nextImg, nextType));
    }

    public void draw(Graphics2D g2) {
        // Desenha todos os blocos ativos
        for (Chunk chunk : activeChunks) {
            chunk.draw(g2, gp.screenWidth, gp.screenHeight);
        }
    }
}
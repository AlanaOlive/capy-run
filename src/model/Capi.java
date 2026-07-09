package model;

import view.GamePanel;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;
import javax.imageio.ImageIO;

public class Capi {
    GamePanel gp;

    // Dimensões originais da sua Sprite
    public final int runSpriteWidth = 5808 / 6;
    public final int runSpriteHeight = 1232;
    public final int scale = 1; // Multiplicador para a tela 1080p

    public final int jumpSpriteWidth = 9840 / 10;   // 354 px
    public final int jumpSpriteHeight = 1456; // 388 px

    // Posições e Sistema de Trilhas
    public int x, y;
    public int currentLane = 1; // 0 = Esquerda, 1 = Centro, 2 = Direita

    // Arrays para a Sprite Sheet
    BufferedImage[] runFrames;
    BufferedImage[] jumpFrames;

    // Controles de Animação e Estados
    int spriteCounter = 0;
    int spriteNum = 0;
    public boolean isJumping = false;

    // Variáveis da Física do Pulo
    public int jumpOffset = 0;        // O quanto a Capi vai "subir" visualmente no eixo Y
    final int maxJumpHeight = 250; // Altura máxima do pulo em pixels

    public Capi(GamePanel gp) {
        this.gp = gp;

        // Posiciona a Capi próxima à base da tela de 1080px
        y = 1080 - 388 - 80;
        updateLanePosition();

        loadSpriteSheet();
    }

    private void loadSpriteSheet() {
        runFrames = new BufferedImage[6];  // 6 quadros de corrida
        jumpFrames = new BufferedImage[10]; // 10 quadros de pulo

        try {
            // Carrega as imagens.
            BufferedImage spriteSheetCapiRun = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/view/characters/capi-correndo.png")));
            BufferedImage spriteSheetCapiJump = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/view/characters/capi-pulando.png")));

            for (int i = 0; i < 6; i++) {
                runFrames[i] = spriteSheetCapiRun.getSubimage(i * runSpriteWidth, 0, runSpriteWidth, runSpriteHeight);
            }

            for (int i = 0; i < 10; i++) {
                jumpFrames[i] = spriteSheetCapiJump.getSubimage(i * jumpSpriteWidth, 0, jumpSpriteWidth, jumpSpriteHeight);
            }

        } catch (IOException e) {
            System.out.println("Erro ao carregar a sprite sheet da Capi! Verifique o caminho das imagens.");
            e.printStackTrace();
        }
    }

    public int activeChunkType = 0;

    public void moveLeft() {
        // Só vira para a esquerda se o cenário atual for Curva Esquerda (tipo 2)
        if (activeChunkType == 2 && !isJumping) {
            currentLane = 0;
            updateLanePosition();
        }
    }

    public void moveRight() {
        // Só vira para a direita se o cenário atual for Curva Direita (tipo 1)
        if (activeChunkType == 1 && !isJumping) {
            currentLane = 2;
            updateLanePosition();
        }
    }

    // Função nova: Puxa a Capi de volta para a trilha central
    public void resetToCenter() {
        if (currentLane != 1) {
            currentLane = 1;
            updateLanePosition();
        }
    }

    // Ativa a mecânica e a animação do pulo
    public void jump() {
            isJumping = true;
            spriteNum = 0;       // Reseta a animação para começar no frame 0 do pulo
            spriteCounter = 0;
            jumpOffset = 0;
    }


    // Calcula o X exato baseado nas trilhas da tela de 1920px
    private void updateLanePosition() {
        int laneWidth = 1920 / 3; // Cada trilha tem 640px

        // Voltando para 354: Centraliza a hitbox da capivara no meio da trilha atual
        x = (currentLane * laneWidth) + (laneWidth / 2) - (354 / 2);
    }

    public void update() {
        spriteCounter++;

        if (!isJumping) {
            jumpOffset = 0;
            if (spriteCounter > 6) {
                spriteNum++;
                if (spriteNum >= runFrames.length) {
                    spriteNum = 0;
                }
                spriteCounter = 0;
            }
        } else {
            if (spriteCounter > 5) {
                spriteNum++;
                spriteCounter = 0;

                if (spriteNum >= jumpFrames.length) {
                    isJumping = false;
                    spriteNum = 0;
                }
            }
            float progress = (float) spriteNum / (jumpFrames.length - 1);
            jumpOffset = (int) (maxJumpHeight * 4 * progress * (1 - progress));
        }
    }

    public void draw(Graphics2D g2) {
        BufferedImage image = null;

        if (isJumping) {
            image = jumpFrames[spriteNum];
        } else {
            image = runFrames[spriteNum];
        }

        if (image != null) {
            g2.drawImage(image, x, y - jumpOffset, 354, 388, null);
        }
    }
}
package view;
import control.Chunk;
import control.KeyHandler;
import control.Sound;
import model.Capi;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

import control.ChunckManager;

public class GamePanel extends JPanel implements Runnable {
    public Sound bgMusic = new Sound();
    public final int screenWidth = 1920; // 480 pixels
    public final int screenHeight = 1080; // 672 pixels
    public Capi capi = new Capi(this);
    ChunckManager chunkManager = new ChunckManager(this); // O Gerenciador
    KeyHandler keyH = new KeyHandler(this, capi);

    // Estados do Jogo
    public final int STATE_PLAYING = 0;
    public final int STATE_GAMEOVER = 1;
    public final int STATE_VICTORY = 2;
    public int gameState = STATE_PLAYING;

    // Imagens de Fim de Jogo
    private BufferedImage kabumImg;
    private BufferedImage[] kabumFrames =  new BufferedImage[10];
    private BufferedImage fimImg;
    private BufferedImage vitoriaImg;
    private BufferedImage capiComemora;

    // Controles da animação de Game Over
    private int kabumSpriteNum = 0;
    private int kabumSpriteCounter = 0;

    // Sistema de Tempo para Vitória (Exemplo: 60 segundos)
    private long startTime;
    private final long targetTimeMillis = 60000; // 60 segundos em milissegundos
    private long timeElapsed = 0;

    Thread gameThread;

    // Construtor
    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.white);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);
        loadUIImages();
        startTime = System.currentTimeMillis();
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
        playBackgroundMusic();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000 / 60; // 1 segundo dividido por 60 frames
        double nextDrawTime = System.nanoTime() + drawInterval;

        while(gameThread != null) {
            update(); // Atualiza posições, colisões, etc.
            repaint(); // Chama o metodo paintComponent para desenhar a tela

            try {
                double remainingTime = nextDrawTime - System.nanoTime();
                remainingTime = remainingTime / 1000000;
                if(remainingTime < 0) remainingTime = 0;
                Thread.sleep((long) remainingTime);
                nextDrawTime += drawInterval;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void update() {
        if (gameState == STATE_PLAYING) {
            chunkManager.update();
            capi.activeChunkType = chunkManager.activeChunks.get(0).type;
            capi.update();

            // 1. Atualiza e checa o tempo para Vitória
            timeElapsed = System.currentTimeMillis() - startTime;
            if (timeElapsed >= targetTimeMillis) {
                gameState = STATE_VICTORY;
            }

            // 2. Verifica as colisões (Condições de Perda)
            checkCollisions();

        } else if (gameState == STATE_GAMEOVER) {
            // Lógica para animar a explosão lentamente
            if (kabumSpriteNum < 5) { // Só vai até o quadro 5 (o sexto quadro)
                kabumSpriteCounter++;
                if (kabumSpriteCounter > 5) { // Troca de quadro a cada 5 atualizações
                    kabumSpriteNum++;
                    kabumSpriteCounter = 0;
                }
            }
        }
    }

    private void loadUIImages() {
        try {
            kabumImg = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/view/scenarios/stops/Explosion.png")));

            for (int i = 0; i < 6; i++) {
                kabumFrames[i] = kabumImg.getSubimage(i * 96, 0, 96, 96);
            }

            fimImg = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/view/scenarios/stops/fim.png")));
            vitoriaImg = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/view/scenarios/stops/Santuario vitoria.png")));
            capiComemora = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/view/characters/Capi_Comemorando.png")));
        } catch (IOException e) {
            System.out.println("Erro ao carregar imagens de UI!");
            e.printStackTrace();
        }
    }

    private void checkCollisions() {
        var currentChunk = chunkManager.activeChunks.get(0);
        int hitZone = 700;
        if (currentChunk.y >= hitZone && currentChunk.y < hitZone + chunkManager.speed) {

            // REGRA 1: Curva Direita (tipo 1). Capi perde se NÃO estiver na faixa da direita (2)
            if (currentChunk.type == 1 && capi.currentLane != 2) {
                gameState = STATE_GAMEOVER;
            }

            // REGRA 2: Curva Esquerda (tipo 2). Capi perde se NÃO estiver na faixa da esquerda (0)
            else if (currentChunk.type == 2 && capi.currentLane != 0) {
                gameState = STATE_GAMEOVER;
            }

            // REGRA 3: Obstáculo (tipo 3). Capi perde se NÃO estiver pulando
            else if (currentChunk.type == 3 && !capi.isJumping) {
                gameState = STATE_GAMEOVER;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Camadas básicas (Sempre desenhadas ao fundo, mesmo em Game Over)
        chunkManager.draw(g2);
        capi.draw(g2);

        // Se deu Game Over, desenha o 'Kabum' em cima da Capi e a tela de 'Fim' no topo absoluto
        if (gameState == STATE_GAMEOVER) {
            // Desenha apenas o frame exato que a animação mandar
            bgMusic.stop();
            if (kabumFrames[kabumSpriteNum] != null) {
                g2.drawImage(kabumFrames[kabumSpriteNum], capi.x - 50, capi.y - capi.jumpOffset - 50, 450, 450, null);
            }

            // Desenha o cenário 'Fim' preenchendo a tela por cima de tudo
            if (fimImg != null) {
                g2.drawImage(fimImg, 0, 0, screenWidth, screenHeight, null);
            }
            formResetGame(g2);
        }

        // Se o tempo acabou e o jogador venceu
        if (gameState == STATE_VICTORY) {
            bgMusic.stop();
            if (vitoriaImg != null) {
                g2.drawImage(vitoriaImg, 0, 0, screenWidth, screenHeight, null);
                g2.drawImage(capiComemora, 885, 470, 190, 354, null);
            }

            //Reiniciar jogo
            formResetGame(g2);
        }

        if (gameState == STATE_PLAYING) {
            g2.setFont(new Font("Arial", Font.BOLD, 30));
            g2.setColor(Color.WHITE);
            long restantes = (targetTimeMillis - timeElapsed) / 1000;
            g2.drawString("Tempo: " + restantes + "s", 50, 50);
        }

        g2.dispose();
    }

    public void playBackgroundMusic() {
        bgMusic.setFile("/view/aud/musica-fundo.wav");
        bgMusic.play();
        bgMusic.loop();
    }

    public void formResetGame(Graphics2D g2){
        int panelWidth = 600;
        int panelHeight = 200;
        int panelX = screenWidth / 2 - (panelWidth / 2);
        int panelY = 150;

        g2.setColor(new Color(0, 0, 0, 150)); // Preto com opacidade
        g2.fillRect(panelX, panelY, panelWidth, panelHeight);

        // Borda da caixinha
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3));
        g2.drawRect(panelX, panelY, panelWidth, panelHeight);

        g2.setFont(new Font("Arial", Font.BOLD, 30));
        g2.setColor(Color.WHITE);

        g2.drawString("[ R ] - Reiniciar Partida", screenWidth / 2 - 160, panelY + 80);
        g2.drawString("[ ESC ] - Sair do Jogo", screenWidth / 2 - 145, panelY + 150);
    }

    public void resetGame() {
        // 1. Reseta o estado para jogando
        gameState = STATE_PLAYING;

        // 2. Reseta o cronômetro de vitória
        startTime = System.currentTimeMillis();
        timeElapsed = 0;
        playBackgroundMusic();

        // 3. Reseta a Capivara para a posição inicial
        capi.currentLane = 1; // Volta para o centro
        capi.isJumping = false;
        capi.jumpOffset = 0;

        // 4. Limpa os cenários antigos e recria a esteira inicial
        chunkManager.activeChunks.clear();
        chunkManager.activeChunks.add(new Chunk(0, chunkManager.straightImg, 0));
        chunkManager.activeChunks.add(new Chunk(-screenHeight, chunkManager.straightImg, 0));

         kabumSpriteNum = 0;
         kabumSpriteCounter = 0;
    }
}
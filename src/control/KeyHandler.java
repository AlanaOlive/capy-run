package control;
import model.Capi;
import view.GamePanel;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {
    Capi capi;
    GamePanel gp;

    public KeyHandler(GamePanel gp, Capi capi) {
        this.capi = capi;
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        // CONTROLES ENQUANTO JOGA
        if (gp.gameState == gp.STATE_PLAYING) {
            if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
                capi.moveLeft();
            }
            if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
                capi.moveRight();
            }
            if (code == KeyEvent.VK_SPACE) {
                capi.isJumping = true;
            }
        }

        // CONTROLES NA TELA DE VITÓRIA (O FORMULÁRIO)
        else if (gp.gameState == gp.STATE_VICTORY) {
            if (code == KeyEvent.VK_R) {
                gp.resetGame();
            }
            if (code == KeyEvent.VK_ESCAPE) {
                System.exit(0);
            }
        }

        else if (gp.gameState == gp.STATE_GAMEOVER) {
            if (code == KeyEvent.VK_R) {
                gp.resetGame();
            }
            if (code == KeyEvent.VK_ESCAPE) {
                System.exit(0);
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}
}
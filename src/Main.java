import view.GamePanel;

import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        JFrame window = new JFrame("Capi Run: Fuga da Onça");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);

        GamePanel gamePanel = new GamePanel();
        window.add(gamePanel);
        window.pack(); // Ajusta o tamanho da janela ao GamePanel

        window.setLocationRelativeTo(null); // Centraliza na tela
        window.setVisible(true);

        gamePanel.startGameThread(); // Inicia o motor do jogo
    }
}
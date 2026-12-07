package games.arcade.flappybird;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class JogoFlappyBird {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Flappy Bird");
            PainelJogo painel = new PainelJogo();

            janela.add(painel);
            janela.pack();
            janela.setResizable(false);
            janela.setLocationRelativeTo(null);
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setVisible(true);
            painel.requestFocusInWindow();
        });
    }
}

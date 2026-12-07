package games.arcade.tetris;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class JogoTetris {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Tetris");
            PainelTetris painel = new PainelTetris();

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

package application.simuladores.automatocelular;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class JogoDaVida {

    private static final int LINHAS  = 70;
    private static final int COLUNAS = 110;

    // --- CRIA E EXIBE A JANELA DO JOGO DA VIDA ---
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Jogo da Vida - Autômato Celular");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            PainelVida painel = new PainelVida(LINHAS, COLUNAS);

            frame.add(painel);
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            painel.requestFocusInWindow();
        });
    }
}

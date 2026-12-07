package games.tabuleiro.xadrez;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class JogoXadrez {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(JogoXadrez::criarJanela);
    }

    private static void criarJanela() {
        JFrame janela = new JFrame("Xadrez vs IA");
        JLabel lblStatus = new JLabel(" ");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        PainelXadrez painel = new PainelXadrez(lblStatus);

        JMenu menu = new JMenu("Jogo");
        JMenuItem novo = new JMenuItem("Novo jogo (N)");
        JMenuItem desfazer = new JMenuItem("Desfazer jogada (U)");
        JMenuItem sair = new JMenuItem("Sair");

        novo.addActionListener(e -> painel.novoJogo());
        desfazer.addActionListener(e -> painel.desfazer());
        sair.addActionListener(e -> janela.dispose());
        menu.add(novo);
        menu.add(desfazer);
        menu.addSeparator();
        menu.add(sair);

        JMenuBar barra = new JMenuBar();
        barra.add(menu);
        janela.setJMenuBar(barra);

        registrarAtalho(painel, KeyEvent.VK_N, "novo", painel::novoJogo);
        registrarAtalho(painel, KeyEvent.VK_U, "desfazer", painel::desfazer);

        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        janela.setLayout(new BorderLayout());
        janela.add(painel, BorderLayout.CENTER);
        janela.add(lblStatus, BorderLayout.SOUTH);
        janela.pack();
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
        painel.novoJogo();
    }

    private static void registrarAtalho(JComponent componente, int tecla, String nome, Runnable acao) {
        componente.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla, 0), nome);
        componente.getActionMap().put(nome, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acao.run();
            }
        });
    }
}

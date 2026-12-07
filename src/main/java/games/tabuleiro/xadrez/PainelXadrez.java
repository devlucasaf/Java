package games.tabuleiro.xadrez;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PainelXadrez extends JPanel {

    private static final Color CLARA   = new Color(240, 217, 181);
    private static final Color ESCURA  = new Color(181, 136, 99);
    private static final Color ULTIMO  = new Color(205, 210, 106, 170);
    private static final Color SELECAO = new Color(106, 170, 100, 200);
    private static final Color XEQUE   = new Color(220, 50, 50, 180);
    private static final Color DESTINO = new Color(30, 30, 30, 90);

    private static final long       TEMPO_IA_MS = 1500;
    private static final String[]   OPCOES_PROMOCAO = {"Dama", "Torre", "Bispo", "Cavalo"};
    private static final TipoPeca[] TIPOS_PROMOCAO = {TipoPeca.DAMA, TipoPeca.TORRE, TipoPeca.BISPO, TipoPeca.CAVALO};

    private final JLabel    lblStatus;
    private Tabuleiro       tabuleiro = new Tabuleiro();
    private Cor             corHumano = Cor.BRANCAS;
    private int             selecionada = -1;
    private List<Movimento> listaDestinos = List.of();
    private Movimento       ultimo;
    private Situacao        situacao = Situacao.EM_ANDAMENTO;
    private boolean         pensando;
    private int             geracao;

    public PainelXadrez(JLabel lblStatus) {
        this.lblStatus = lblStatus;
        setPreferredSize(new Dimension(640, 640));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                clicar(e.getX(), e.getY());
            }
        });
    }

    // --- CONTROLE DE PARTIDA ---
    public void novoJogo() {
        String[] opcoes = {"Brancas", "Pretas"};
        int escolha = JOptionPane.showOptionDialog(this, "Com qual cor você quer jogar?", "Novo jogo",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        corHumano = escolha == 1 ? Cor.PRETAS : Cor.BRANCAS;
        geracao++;
        pensando = false;
        tabuleiro = new Tabuleiro();
        ultimo = null;
        limparSelecao();
        atualizar();
        iniciarIA();
    }

    public void desfazer() {
        if (tabuleiro.tamanhoHistorico() == 0) {
            return;
        }

        geracao++;
        pensando = false;
        tabuleiro.desfazer();
        while (tabuleiro.getVez() != corHumano && tabuleiro.tamanhoHistorico() > 0) {
            tabuleiro.desfazer();
        }
        ultimo = tabuleiro.ultimoMovimento();
        limparSelecao();
        atualizar();
        iniciarIA();
    }

    private void jogar(Movimento m) {
        tabuleiro.fazer(m);
        ultimo = m;
        limparSelecao();
        atualizar();
    }

    private void iniciarIA() {
        if (tabuleiro.getVez() == corHumano || situacao.terminal()) {
            return;
        }

        pensando = true;
        atualizar();
        int minhaGeracao = geracao;
        Tabuleiro copia = tabuleiro.copia();
        new SwingWorker<Movimento, Void>() {
            @Override
            protected Movimento doInBackground() {
                return new IA().melhorMovimento(copia, TEMPO_IA_MS);
            }

            @Override
            protected void done() {
                if (minhaGeracao != geracao) {
                    return;
                }

                pensando = false;
                try {
                    Movimento m = get();
                    if (m != null) {
                        jogar(m);
                    }
                } catch (InterruptedException | ExecutionException e) {
                    lblStatus.setText("Erro na IA: " + e.getMessage());
                }
                atualizar();
            }
        }.execute();
    }

    // --- ENTRADA DO MOUSE ---
    private void clicar(int px, int py) {
        if (pensando || situacao.terminal() || tabuleiro.getVez() != corHumano) {
            return;
        }

        int t = tamanhoCasa();
        int x0 = (getWidth() - 8 * t) / 2;
        int y0 = (getHeight() - 8 * t) / 2;
        if (px < x0 || py < y0 || px >= x0 + 8 * t || py >= y0 + 8 * t) {
            return;
        }

        int casa = casaNaTela((py - y0) / t, (px - x0) / t);
        if (selecionada >= 0) {
            List<Movimento> escolhidos = listaDestinos.stream().filter(m -> m.destino() == casa).toList();
            if (!escolhidos.isEmpty()) {
                Movimento m = escolhidos.size() == 1 ? escolhidos.get(0) : escolherPromocao(escolhidos);
                if (m == null) {
                    return;
                }

                jogar(m);
                iniciarIA();
                return;
            }
        }

        Peca p = tabuleiro.peca(casa);
        if (p != null && p.cor() == corHumano && casa != selecionada) {
            selecionada = casa;
            listaDestinos = tabuleiro.movimentosLegais().stream().filter(m -> m.origem() == casa).toList();
        } else {
            limparSelecao();
        }
        repaint();
    }

    private Movimento escolherPromocao(List<Movimento> opcoes) {
        int escolha = JOptionPane.showOptionDialog(this, "Promover o peão para:", "Promoção",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, OPCOES_PROMOCAO, OPCOES_PROMOCAO[0]);
        if (escolha < 0) {
            return null;
        }

        TipoPeca tipo = TIPOS_PROMOCAO[escolha];
        return opcoes.stream().filter(m -> m.promocao() == tipo).findFirst().orElse(null);
    }

    private void limparSelecao() {
        selecionada = -1;
        listaDestinos = List.of();
    }

    // --- ESTADO ---
    private void atualizar() {
        situacao = tabuleiro.situacao();
        String nomeVez = tabuleiro.getVez().nome();
        String quem = tabuleiro.getVez() == corHumano ? "você" : "IA";
        String texto = switch (situacao) {
            case XEQUE_MATE -> {
                Cor vencedor = tabuleiro.getVez().oposta();
                yield "Xeque-mate! As " + vencedor.nome() + " vencem — "
                        + (vencedor == corHumano ? "você venceu!" : "a IA venceu.");
            }
            case AFOGAMENTO -> "Empate por afogamento.";
            case EMPATE_50_LANCES -> "Empate pela regra dos 50 lances.";
            case EMPATE_MATERIAL -> "Empate por material insuficiente.";
            case EMPATE_REPETICAO -> "Empate por tripla repetição.";
            case XEQUE -> "Xeque! Vez das " + nomeVez + " (" + quem + ")";
            case EM_ANDAMENTO -> "Vez das " + nomeVez + " (" + quem + ")";
        };

        if (pensando) {
            texto += " — IA pensando...";
        }
        if (ultimo != null) {
            texto += "   |   Último lance: " + ultimo;
        }
        lblStatus.setText(texto + "   |   [N] novo jogo  [U] desfazer");
        repaint();
    }

    // --- DESENHO ---
    private int tamanhoCasa() {
        return Math.max(1, Math.min(getWidth(), getHeight()) / 8);
    }

    private int casaNaTela(int linhaTela, int colunaTela) {
        return corHumano == Cor.BRANCAS ? (7 - linhaTela) * 8 + colunaTela : linhaTela * 8 + (7 - colunaTela);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int t = tamanhoCasa();
        int x0 = (getWidth() - 8 * t) / 2;
        int y0 = (getHeight() - 8 * t) / 2;
        Font fontePeca = new Font("Segoe UI Symbol", Font.PLAIN, (int) (t * 0.78));
        Font fonteCoord = new Font(Font.SANS_SERIF, Font.BOLD, Math.max(9, t / 7));
        boolean xeque = tabuleiro.emXeque();

        for (int linhaTela = 0; linhaTela < 8; linhaTela++) {
            for (int colunaTela = 0; colunaTela < 8; colunaTela++) {
                int casa = casaNaTela(linhaTela, colunaTela);
                int x = x0 + colunaTela * t;
                int y = y0 + linhaTela * t;
                boolean escura = (casa / 8 + casa % 8) % 2 == 0;

                g2.setColor(escura ? ESCURA : CLARA);
                g2.fillRect(x, y, t, t);
                if (ultimo != null && (casa == ultimo.origem() || casa == ultimo.destino())) {
                    g2.setColor(ULTIMO);
                    g2.fillRect(x, y, t, t);
                }
                if (casa == selecionada) {
                    g2.setColor(SELECAO);
                    g2.fillRect(x, y, t, t);
                }

                Peca p = tabuleiro.peca(casa);
                if (xeque && casa == tabuleiro.casaDoRei(tabuleiro.getVez())) {
                    g2.setColor(XEQUE);
                    g2.fillOval(x + 2, y + 2, t - 4, t - 4);
                }
                if (p != null) {
                    desenharPeca(g2, p, fontePeca, x, y, t);
                }

                desenharDestino(g2, casa, p != null, x, y, t);

                g2.setFont(fonteCoord);
                g2.setColor(escura ? CLARA : ESCURA);
                if (colunaTela == 0) {
                    g2.drawString(String.valueOf((char) ('1' + casa / 8)), x + 3, y + fonteCoord.getSize() + 1);
                }
                if (linhaTela == 7) {
                    g2.drawString(String.valueOf((char) ('a' + casa % 8)), x + t - fonteCoord.getSize(), y + t - 4);
                }
            }
        }
    }

    private void desenharPeca(Graphics2D g2, Peca p, Font fonte, int x, int y, int t) {
        g2.setFont(fonte);
        FontMetrics fm = g2.getFontMetrics();
        String glifo = String.valueOf(p.simbolo());
        int gx = x + (t - fm.stringWidth(glifo)) / 2;
        int gy = y + (t - fm.getHeight()) / 2 + fm.getAscent();
        if (p.cor() == Cor.BRANCAS) {
            g2.setColor(Color.WHITE);
            g2.drawString(String.valueOf(p.tipo().simbolo(Cor.PRETAS)), gx, gy);
        }
        g2.setColor(Color.BLACK);
        g2.drawString(glifo, gx, gy);
    }

    private void desenharDestino(Graphics2D g2, int casa, boolean ocupada, int x, int y, int t) {
        for (Movimento m : listaDestinos) {
            if (m.destino() != casa) {
                continue;
            }

            g2.setColor(DESTINO);
            if (ocupada || m.enPassant()) {
                g2.setStroke(new BasicStroke(Math.max(3, t / 14f)));
                g2.drawOval(x + 3, y + 3, t - 6, t - 6);
            } else {
                int r = t / 3;
                g2.fillOval(x + (t - r) / 2, y + (t - r) / 2, r, r);
            }
            return;
        }
    }
}

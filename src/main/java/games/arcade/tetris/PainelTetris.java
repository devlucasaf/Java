package games.arcade.tetris;

import javax.swing.JPanel;
import javax.swing.Timer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class PainelTetris extends JPanel implements ActionListener {

    private final int               tamanhoCelula = 30;
    private final int               margem = 20;
    private final int               larguraLateral = 150;
    private final int               tabuleiroX = margem * 2 + larguraLateral;
    private final int               tabuleiroY = margem;
    private final int               larguraTabuleiro = Tabuleiro.COLUNAS * tamanhoCelula;
    private final int               alturaTabuleiro = Tabuleiro.LINHAS * tamanhoCelula;
    private final int               lateralDireitaX = tabuleiroX + larguraTabuleiro + margem;
    private final int               largura = lateralDireitaX + larguraLateral + margem;
    private final int               altura = alturaTabuleiro + margem * 2;

    private final Color             corFundo = new Color(18, 18, 30);
    private final Color             corGrade = new Color(40, 40, 60);
    private final Color             corPainel = new Color(28, 28, 45);

    private final Tabuleiro         tabuleiro = new Tabuleiro();
    private final Timer             timer;
    private long                    ultimoInstante;
    private boolean                 pausado = false;

    public PainelTetris() {
        this.setPreferredSize(new Dimension(largura, altura));
        this.setBackground(corFundo);
        this.setFocusable(true);

        this.addKeyListener(new ControleTeclado());

        ultimoInstante = System.nanoTime();
        timer = new Timer(16, this);
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long agora = System.nanoTime();
        long decorrido = (agora - ultimoInstante) / 1_000_000;
        ultimoInstante = agora;

        if (!pausado) {
            tabuleiro.atualizar(Math.min(decorrido, 100));
        }
        repaint();
    }

    private void reiniciar() {
        tabuleiro.reiniciar();
        pausado = false;
        ultimoInstante = System.nanoTime();
    }

    // --- DESENHO ---

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        desenharTabuleiro(g2);
        desenharLateralEsquerda(g2);
        desenharLateralDireita(g2);

        if (tabuleiro.isFimDeJogo()) {
            desenharSobreposicao(g2, "FIM DE JOGO", "Pressione R para reiniciar");
        } else if (pausado) {
            desenharSobreposicao(g2, "PAUSADO", "Pressione P para continuar");
        }
    }

    private void desenharTabuleiro(Graphics2D g2) {
        g2.setColor(Color.BLACK);
        g2.fillRect(tabuleiroX, tabuleiroY, larguraTabuleiro, alturaTabuleiro);

        g2.setColor(corGrade);
        for (int coluna = 0; coluna <= Tabuleiro.COLUNAS; coluna++) {
            int x = tabuleiroX + coluna * tamanhoCelula;
            g2.drawLine(x, tabuleiroY, x, tabuleiroY + alturaTabuleiro);
        }
        for (int linha = 0; linha <= Tabuleiro.LINHAS; linha++) {
            int y = tabuleiroY + linha * tamanhoCelula;
            g2.drawLine(tabuleiroX, y, tabuleiroX + larguraTabuleiro, y);
        }

        for (int linha = 0; linha < Tabuleiro.LINHAS; linha++) {
            for (int coluna = 0; coluna < Tabuleiro.COLUNAS; coluna++) {
                Tetromino tipo = tabuleiro.getCelula(linha, coluna);
                if (tipo != null) {
                    desenharBloco(g2, tabuleiroX + coluna * tamanhoCelula, tabuleiroY + linha * tamanhoCelula,
                            tamanhoCelula, tipo.getCor());
                }
            }
        }

        if (!tabuleiro.isFimDeJogo()) {
            Peca fantasma = tabuleiro.getPecaFantasma();
            Color corPeca = fantasma.getTipo().getCor();
            g2.setStroke(new BasicStroke(2f));
            for (int[] celula : fantasma.getCelulas()) {
                if (celula[1] < 0) {
                    continue;
                }
                g2.setColor(new Color(corPeca.getRed(), corPeca.getGreen(), corPeca.getBlue(), 60));
                g2.fillRect(tabuleiroX + celula[0] * tamanhoCelula + 2, tabuleiroY + celula[1] * tamanhoCelula + 2,
                        tamanhoCelula - 4, tamanhoCelula - 4);
                g2.setColor(new Color(corPeca.getRed(), corPeca.getGreen(), corPeca.getBlue(), 160));
                g2.drawRect(tabuleiroX + celula[0] * tamanhoCelula + 2, tabuleiroY + celula[1] * tamanhoCelula + 2,
                        tamanhoCelula - 4, tamanhoCelula - 4);
            }
            g2.setStroke(new BasicStroke(1f));
        }

        Peca atual = tabuleiro.getPecaAtual();
        for (int[] celula : atual.getCelulas()) {
            if (celula[1] < 0) {
                continue;
            }
            desenharBloco(g2, tabuleiroX + celula[0] * tamanhoCelula, tabuleiroY + celula[1] * tamanhoCelula,
                    tamanhoCelula, atual.getTipo().getCor());
        }

        g2.setColor(new Color(90, 90, 130));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRect(tabuleiroX - 2, tabuleiroY - 2, larguraTabuleiro + 4, alturaTabuleiro + 4);
        g2.setStroke(new BasicStroke(1f));
    }

    private void desenharBloco(Graphics2D g2, int x, int y, int tamanho, Color cor) {
        g2.setPaint(new GradientPaint(x, y, cor.brighter(), x + tamanho, y + tamanho, cor.darker()));
        g2.fillRoundRect(x + 1, y + 1, tamanho - 2, tamanho - 2, 6, 6);
        g2.setColor(new Color(255, 255, 255, 70));
        g2.fillRoundRect(x + 4, y + 4, tamanho - 8, (tamanho - 8) / 3, 4, 4);
        g2.setColor(cor.darker().darker());
        g2.drawRoundRect(x + 1, y + 1, tamanho - 2, tamanho - 2, 6, 6);
    }

    private void desenharLateralEsquerda(Graphics2D g2) {
        int x = margem;
        desenharCaixa(g2, x, tabuleiroY, larguraLateral, 120, "SEGURAR (C)");
        if (tabuleiro.getPecaSegurada() != null) {
            desenharMiniatura(g2, tabuleiro.getPecaSegurada(), x, tabuleiroY + 30, larguraLateral, 90,
                    !tabuleiro.podeSegurar());
        }

        int ajudaY = tabuleiroY + 150;
        desenharCaixa(g2, x, ajudaY, larguraLateral, 250, "CONTROLES");
        g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g2.setColor(new Color(200, 200, 220));
        String[] controles = {
            "← →   mover",
            "↓     descer",
            "ESPAÇO  cair",
            "↑ / X horário",
            "Z     anti-hor.",
            "C     segurar",
            "P     pausar",
            "R     reiniciar"
        };

        for (int i = 0; i < controles.length; i++) {
            g2.drawString(controles[i], x + 12, ajudaY + 50 + i * 24);
        }
    }

    private void desenharLateralDireita(Graphics2D g2) {
        int x = lateralDireitaX;
        int alturaFila = 30 + Tabuleiro.TAMANHO_FILA * 80;
        desenharCaixa(g2, x, tabuleiroY, larguraLateral, alturaFila, "PRÓXIMAS");
        List<Tetromino> fila = tabuleiro.getFila();
        for (int i = 0; i < fila.size(); i++) {
            desenharMiniatura(g2, fila.get(i), x, tabuleiroY + 30 + i * 80, larguraLateral, 80, false);
        }

        int infoY = tabuleiroY + alturaFila + margem;
        desenharCaixa(g2, x, infoY, larguraLateral, 210, "PLACAR");
        desenharInformacao(g2, "Pontos", String.valueOf(tabuleiro.getPontos()), x, infoY + 55);
        desenharInformacao(g2, "Nível", String.valueOf(tabuleiro.getNivel()), x, infoY + 115);
        desenharInformacao(g2, "Linhas", String.valueOf(tabuleiro.getLinhas()), x, infoY + 175);
    }

    private void desenharInformacao(Graphics2D g2, String rotulo, String valor, int x, int y) {
        g2.setColor(new Color(150, 150, 180));
        g2.setFont(new Font("Helvetica", Font.PLAIN, 14));
        g2.drawString(rotulo, x + 12, y);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Helvetica", Font.BOLD, 24));
        g2.drawString(valor, x + 12, y + 28);
    }

    private void desenharCaixa(Graphics2D g2, int x, int y, int largura, int altura, String titulo) {
        g2.setColor(corPainel);
        g2.fillRoundRect(x, y, largura, altura, 14, 14);
        g2.setColor(new Color(90, 90, 130));
        g2.drawRoundRect(x, y, largura, altura, 14, 14);
        g2.setColor(new Color(220, 220, 255));
        g2.setFont(new Font("Helvetica", Font.BOLD, 14));
        g2.drawString(titulo, x + 12, y + 22);
    }

    private void desenharMiniatura(Graphics2D g2, Tetromino tipo, int x, int y, int largura, int altura, boolean esmaecida) {
        int tamanho = 20;
        int[][] celulas = tipo.getCelulas(0);
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int[] celula : celulas) {
            minX = Math.min(minX, celula[0]);
            maxX = Math.max(maxX, celula[0]);
            minY = Math.min(minY, celula[1]);
            maxY = Math.max(maxY, celula[1]);
        }

        int larguraPeca = (maxX - minX + 1) * tamanho;
        int alturaPeca = (maxY - minY + 1) * tamanho;
        int inicioX = x + (largura - larguraPeca) / 2;
        int inicioY = y + (altura - alturaPeca) / 2;
        Color cor = esmaecida ? Color.GRAY : tipo.getCor();
        for (int[] celula : celulas) {
            desenharBloco(g2,
                    inicioX + (celula[0] - minX) * tamanho,
                    inicioY + (celula[1] - minY) * tamanho,
                    tamanho, cor);
        }
    }

    private void desenharSobreposicao(Graphics2D g2, String titulo, String subtitulo) {
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRect(tabuleiroX, tabuleiroY, larguraTabuleiro, alturaTabuleiro);

        g2.setFont(new Font("Helvetica", Font.BOLD, 36));
        FontMetrics metricas = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        g2.drawString(titulo, tabuleiroX + (larguraTabuleiro - metricas.stringWidth(titulo)) / 2,
                tabuleiroY + alturaTabuleiro / 2);

        g2.setFont(new Font("Helvetica", Font.PLAIN, 16));
        metricas = g2.getFontMetrics();
        g2.setColor(new Color(200, 200, 220));
        g2.drawString(subtitulo, tabuleiroX + (larguraTabuleiro - metricas.stringWidth(subtitulo)) / 2,
                tabuleiroY + alturaTabuleiro / 2 + 36);
    }

    // --- CONTROLES ---

    private class ControleTeclado extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {
            int tecla = e.getKeyCode();

            if (tecla == KeyEvent.VK_R) {
                reiniciar();
                return;
            }

            if (tecla == KeyEvent.VK_P && !tabuleiro.isFimDeJogo()) {
                pausado = !pausado;
                repaint();
                return;
            }

            if (pausado || tabuleiro.isFimDeJogo()) {
                return;
            }

            switch (tecla) {
                case KeyEvent.VK_LEFT -> tabuleiro.moverEsquerda();
                case KeyEvent.VK_RIGHT -> tabuleiro.moverDireita();
                case KeyEvent.VK_DOWN -> tabuleiro.descerSuave();
                case KeyEvent.VK_SPACE -> tabuleiro.quedaRapida();
                case KeyEvent.VK_UP, KeyEvent.VK_X -> tabuleiro.girar(true);
                case KeyEvent.VK_Z -> tabuleiro.girar(false);
                case KeyEvent.VK_C -> tabuleiro.segurar();
                default -> {
                    return;
                }
            }
            repaint();
        }
    }
}

package application.simuladores.automatocelular;

import javax.swing.JPanel;
import javax.swing.Timer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;

public class PainelVida extends JPanel {

    private static final int    TAMANHO_CELULA = 10;
    private static final int    ALTURA_HUD = 46;
    private static final int    ATRASO_MINIMO = 10;
    private static final int    ATRASO_MAXIMO = 1000;

    private static final Color  COR_FUNDO = new Color(18, 18, 24);
    private static final Color  COR_LINHA = new Color(40, 40, 52);
    private static final Color  COR_VIVA = new Color(90, 220, 120);
    private static final Color  COR_HUD = new Color(30, 30, 40);

    private final Grade         grade;
    private final Timer         timer;
    private final Random        random = new Random();
    private Regra               regra = Regra.CONWAY;
    private int                 atrasoMs = 80;
    private boolean             estadoPincel;
    private int                 ultimaLinha = -1;
    private int                 ultimaColuna = -1;

    public PainelVida(int linhas, int colunas) {
        this.grade = new Grade(linhas, colunas);
        this.timer = new Timer(atrasoMs, e -> {
            grade.avancar(regra);
            repaint();
        });

        setBackground(COR_FUNDO);
        setPreferredSize(new Dimension(colunas * TAMANHO_CELULA, linhas * TAMANHO_CELULA + ALTURA_HUD));
        setFocusable(true);

        grade.carregar(Padrao.PLANADOR);
        configurarMouse();
        configurarTeclado();
    }

    // --- CLIQUE ALTERNA A CÉLULA ---
    private void configurarMouse() {
        MouseAdapter adaptador = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                int linha = linhaEm(e.getY());
                int coluna = colunaEm(e.getX());
                if (!dentroDaGrade(linha, coluna)) {
                    return;
                }

                estadoPincel = !grade.isViva(linha, coluna);
                pintar(linha, coluna);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int linha = linhaEm(e.getY());
                int coluna = colunaEm(e.getX());
                if (!dentroDaGrade(linha, coluna) || (linha == ultimaLinha && coluna == ultimaColuna)) {
                    return;
                }

                pintar(linha, coluna);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                ultimaLinha = -1;
                ultimaColuna = -1;
            }
        };
        addMouseListener(adaptador);
        addMouseMotionListener(adaptador);
    }

    private void configurarTeclado() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_SPACE -> alternarExecucao();
                    case KeyEvent.VK_N -> passoUnico();
                    case KeyEvent.VK_C -> {
                        pausar();
                        grade.limpar();
                    }
                    case KeyEvent.VK_R -> grade.aleatorizar(random, 0.25);
                    case KeyEvent.VK_T -> regra = regra.proxima();
                    case KeyEvent.VK_1, KeyEvent.VK_NUMPAD1 -> carregar(Padrao.PLANADOR);
                    case KeyEvent.VK_2, KeyEvent.VK_NUMPAD2 -> carregar(Padrao.PULSAR);
                    case KeyEvent.VK_3, KeyEvent.VK_NUMPAD3 -> carregar(Padrao.CANHAO_DE_GOSPER);
                    case KeyEvent.VK_4, KeyEvent.VK_NUMPAD4 -> carregar(Padrao.BOLOTA);
                    case KeyEvent.VK_ADD, KeyEvent.VK_PLUS, KeyEvent.VK_EQUALS -> ajustarVelocidade(true);
                    case KeyEvent.VK_SUBTRACT, KeyEvent.VK_MINUS -> ajustarVelocidade(false);
                    default -> {
                        return;
                    }
                }
                repaint();
            }
        });
    }

    private void alternarExecucao() {
        if (timer.isRunning()) {
            timer.stop();
        } else {
            timer.start();
        }
    }

    private void pausar() {
        timer.stop();
    }

    private void passoUnico() {
        pausar();
        grade.avancar(regra);
    }

    private void carregar(Padrao padrao) {
        if (padrao == Padrao.CANHAO_DE_GOSPER) {
            grade.limpar();
            grade.inserir(padrao, 4, 4);
        } else {
            grade.carregar(padrao);
        }
    }

    // --- "+" ACELERA (MENOR ATRASO) E "-" DESACELERA ---
    private void ajustarVelocidade(boolean acelerar) {
        atrasoMs = acelerar ? Math.max(ATRASO_MINIMO, atrasoMs / 2) : Math.min(ATRASO_MAXIMO, atrasoMs * 2);
        timer.setDelay(atrasoMs);
    }

    private void pintar(int linha, int coluna) {
        grade.definir(linha, coluna, estadoPincel);
        ultimaLinha = linha;
        ultimaColuna = coluna;
        repaint();
    }

    private int linhaEm(int y) {
        return y < ALTURA_HUD ? -1 : (y - ALTURA_HUD) / TAMANHO_CELULA;
    }

    private int colunaEm(int x) {
        return x < 0 ? -1 : x / TAMANHO_CELULA;
    }

    private boolean dentroDaGrade(int linha, int coluna) {
        return linha >= 0 && linha < grade.getLinhas() && coluna >= 0 && coluna < grade.getColunas();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        desenharGrade(g2);
        desenharHud(g2);
    }

    private void desenharGrade(Graphics2D g2) {
        int largura = grade.getColunas() * TAMANHO_CELULA;
        int altura = grade.getLinhas() * TAMANHO_CELULA;

        g2.setColor(COR_LINHA);
        g2.setStroke(new BasicStroke(1));
        for (int c = 0; c <= grade.getColunas(); c++) {
            g2.drawLine(c * TAMANHO_CELULA, ALTURA_HUD, c * TAMANHO_CELULA, ALTURA_HUD + altura);
        }
        for (int l = 0; l <= grade.getLinhas(); l++) {
            g2.drawLine(0, ALTURA_HUD + l * TAMANHO_CELULA, largura, ALTURA_HUD + l * TAMANHO_CELULA);
        }

        g2.setColor(COR_VIVA);
        for (int l = 0; l < grade.getLinhas(); l++) {
            for (int c = 0; c < grade.getColunas(); c++) {
                if (grade.isViva(l, c)) {
                    g2.fillRect(c * TAMANHO_CELULA + 1, ALTURA_HUD + l * TAMANHO_CELULA + 1,
                            TAMANHO_CELULA - 1, TAMANHO_CELULA - 1);
                }
            }
        }
    }

    private void desenharHud(Graphics2D g2) {
        g2.setColor(COR_HUD);
        g2.fillRect(0, 0, getWidth(), ALTURA_HUD);

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        g2.setColor(Color.WHITE);
        g2.drawString(String.format("Geração: %-7d Vivas: %-6d Regra: %-24s Atraso: %d ms  [%s]",
                grade.getGeracao(), grade.contarVivas(), regra, atrasoMs,
                timer.isRunning() ? "EXECUTANDO" : "PAUSADO"), 10, 18);

        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("ESPAÇO play/pause | N passo | C limpar | R aleatório | T regra | "
                + "1 planador 2 pulsar 3 canhão 4 bolota | +/- velocidade | mouse: desenhar", 10, 37);
    }
}

package games.arcade.flappybird;

import javax.swing.JPanel;
import javax.swing.Timer;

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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class PainelJogo extends JPanel implements ActionListener {

    private enum Estado { INICIO, JOGANDO, FIM_DE_JOGO }

    private final int               largura = 480;
    private final int               altura = 720;
    private final int               alturaChao = 100;
    private final double            chao = altura - alturaChao;
    private final double            velocidadeCanos = 180;
    private final double            espacamentoCanos = 260;
    private final double            margemAbertura = 90;

    private final Path              arquivoRecorde = Path.of(System.getProperty("user.home"), ".flappybird_recorde");
    private final Random            aleatorio = new Random();
    private final Passaro           passaro = new Passaro(130, altura / 2.0);
    private final List<Cano>        canos = new ArrayList<>();
    private final List<double[]>    nuvens = new ArrayList<>();

    private Estado                  estado = Estado.INICIO;
    private int                     pontos = 0;
    private int                     recorde;
    private boolean                 novoRecorde = false;

    private double                  tempoTotal = 0;
    private double                  tempoFimDeJogo = 0;
    private double                  deslocamentoMorros = 0;
    private double                  deslocamentoChao = 0;
    private long                    ultimoInstante;
    private final Timer             timer;

    public PainelJogo() {
        this.setPreferredSize(new Dimension(largura, altura));
        this.setFocusable(true);

        this.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_UP) {
                    acionar();
                }
            }
        });
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                acionar();
            }
        });

        recorde = carregarRecorde();
        for (int i = 0; i < 6; i++) {
            nuvens.add(new double[] {aleatorio.nextDouble() * largura, 40 + aleatorio.nextDouble() * 220,
                    0.6 + aleatorio.nextDouble() * 0.8});
        }

        ultimoInstante = System.nanoTime();
        timer = new Timer(1000 / 60, this);
        timer.start();
    }

    // --- ESTADOS ---

    private void acionar() {
        switch (estado) {
            case INICIO -> {
                estado = Estado.JOGANDO;
                passaro.bater();
            }
            case JOGANDO -> passaro.bater();
            case FIM_DE_JOGO -> {
                if (tempoFimDeJogo > 0.6) {
                    reiniciar();
                }
            }
        }
    }

    private void reiniciar() {
        canos.clear();
        pontos = 0;
        novoRecorde = false;
        passaro.reiniciar(altura / 2.0);
        estado = Estado.INICIO;
    }

    private void encerrar() {
        if (estado == Estado.FIM_DE_JOGO) {
            return;
        }

        estado = Estado.FIM_DE_JOGO;
        tempoFimDeJogo = 0;
        if (pontos > recorde) {
            recorde = pontos;
            novoRecorde = true;
            salvarRecorde();
        }
    }

    // --- ATUALIZAÇÃO ---

    @Override
    public void actionPerformed(ActionEvent e) {
        long agora = System.nanoTime();
        double dt = Math.min((agora - ultimoInstante) / 1_000_000_000.0, 0.05);
        ultimoInstante = agora;

        atualizar(dt);
        repaint();
    }

    private void atualizar(double dt) {
        tempoTotal += dt;

        if (estado != Estado.FIM_DE_JOGO) {
            atualizarCenario(dt);
        }

        switch (estado) {
            case INICIO -> passaro.flutuar(tempoTotal, altura / 2.0 - 40);
            case JOGANDO -> atualizarJogo(dt);
            case FIM_DE_JOGO -> {
                tempoFimDeJogo += dt;
                passaro.atualizar(dt);
                passaro.limitarAoChao(chao);
            }
        }
    }

    private void atualizarCenario(double dt) {
        for (double[] nuvem : nuvens) {
            nuvem[0] -= 20 * nuvem[2] * dt;
            if (nuvem[0] < -120 * nuvem[2]) {
                nuvem[0] = largura + 20;
                nuvem[1] = 40 + aleatorio.nextDouble() * 220;
            }
        }
        deslocamentoMorros = (deslocamentoMorros + 45 * dt) % 240;
        deslocamentoChao = (deslocamentoChao + velocidadeCanos * dt) % 40;
    }

    private void atualizarJogo(double dt) {
        passaro.atualizar(dt);

        if (canos.isEmpty() || canos.get(canos.size() - 1).getX() < largura - espacamentoCanos) {
            double minimo = margemAbertura + Cano.ABERTURA / 2;
            double maximo = chao - margemAbertura - Cano.ABERTURA / 2;
            canos.add(new Cano(largura + 20, minimo + aleatorio.nextDouble() * (maximo - minimo)));
        }

        Iterator<Cano> iterador = canos.iterator();
        while (iterador.hasNext()) {
            Cano cano = iterador.next();
            cano.atualizar(dt, velocidadeCanos);

            if (!cano.isPontuado() && cano.foiUltrapassado(passaro)) {
                cano.setPontuado(true);
                pontos++;
            }

            if (cano.colide(passaro, chao)) {
                encerrar();
            }

            if (cano.estaForaDaTela()) {
                iterador.remove();
            }
        }

        if (passaro.colideComLimites(0, chao)) {
            passaro.limitarAoChao(chao);
            encerrar();
        }
    }

    // --- RECORDE ---

    private int carregarRecorde() {
        try {
            if (Files.exists(arquivoRecorde)) {
                return Integer.parseInt(Files.readString(arquivoRecorde).trim());
            }
        } catch (IOException | NumberFormatException e) {
            return 0;
        }
        return 0;
    }

    private void salvarRecorde() {
        try {
            Files.writeString(arquivoRecorde, String.valueOf(recorde));
        } catch (IOException e) {
            System.err.println("Não foi possível salvar o recorde: " + e.getMessage());
        }
    }

    // --- DESENHO ---

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        desenharCeu(g2);
        for (Cano cano : canos) {
            cano.desenhar(g2, chao);
        }
        desenharChao(g2);
        passaro.desenhar(g2);

        switch (estado) {
            case INICIO -> desenharTelaInicial(g2);
            case JOGANDO -> desenharTextoCentralizado(g2, String.valueOf(pontos), 64, 90, Color.WHITE);
            case FIM_DE_JOGO -> desenharTelaFimDeJogo(g2);
        }
    }

    private void desenharCeu(Graphics2D g2) {
        g2.setPaint(new GradientPaint(0, 0, new Color(80, 180, 230), 0, (float) chao, new Color(190, 235, 250)));
        g2.fillRect(0, 0, largura, (int) chao);

        for (double[] nuvem : nuvens) {
            desenharNuvem(g2, nuvem[0], nuvem[1], nuvem[2]);
        }

        g2.setColor(new Color(120, 190, 120));
        for (int i = -1; i < largura / 240 + 2; i++) {
            int base = (int) (i * 240 - deslocamentoMorros);
            g2.fillOval(base, (int) chao - 90, 260, 180);
        }
        g2.setColor(new Color(90, 170, 90));
        for (int i = -1; i < largura / 120 + 2; i++) {
            int base = (int) (i * 120 - (deslocamentoMorros * 2) % 120);
            g2.fillOval(base, (int) chao - 40, 140, 90);
        }
    }

    private void desenharNuvem(Graphics2D g2, double x, double y, double escala) {
        g2.setColor(new Color(255, 255, 255, 220));
        int s = (int) (40 * escala);
        g2.fillOval((int) x, (int) y, s * 2, s);
        g2.fillOval((int) (x + s * 0.6), (int) (y - s * 0.5), (int) (s * 1.4), (int) (s * 1.2));
        g2.fillOval((int) (x + s * 1.3), (int) y, (int) (s * 1.6), (int) (s * 0.9));
    }

    private void desenharChao(Graphics2D g2) {
        int topo = (int) chao;
        g2.setColor(new Color(110, 200, 60));
        g2.fillRect(0, topo, largura, 18);
        g2.setColor(new Color(80, 160, 40));
        for (int i = -1; i < largura / 40 + 2; i++) {
            int x = (int) (i * 40 - deslocamentoChao);
            g2.fillPolygon(new int[] {x, x + 20, x + 30, x + 10}, new int[] {topo, topo, topo + 18, topo + 18}, 4);
        }
        g2.setColor(new Color(220, 200, 140));
        g2.fillRect(0, topo + 18, largura, alturaChao - 18);
        g2.setColor(new Color(200, 175, 110));
        for (int i = -1; i < largura / 40 + 2; i++) {
            int x = (int) (i * 40 - deslocamentoChao);
            g2.fillOval(x, topo + 40, 14, 6);
            g2.fillOval(x + 20, topo + 70, 10, 5);
        }
        g2.setColor(new Color(90, 70, 30));
        g2.drawLine(0, topo, largura, topo);
    }

    private void desenharTelaInicial(Graphics2D g2) {
        desenharTextoCentralizado(g2, "FLAPPY BIRD", 52, 170, new Color(255, 220, 60));
        desenharTextoCentralizado(g2, "ESPAÇO ou clique para voar", 20, 470, Color.WHITE);
        desenharTextoCentralizado(g2, "Recorde: " + recorde, 22, 510, Color.WHITE);
    }

    private void desenharTelaFimDeJogo(Graphics2D g2) {
        desenharTextoCentralizado(g2, "FIM DE JOGO", 52, 180, new Color(255, 120, 60));

        int caixaX = largura / 2 - 130;
        int caixaY = 220;
        g2.setColor(new Color(250, 235, 180));
        g2.fillRoundRect(caixaX, caixaY, 260, 160, 20, 20);
        g2.setColor(new Color(150, 110, 40));
        g2.drawRoundRect(caixaX, caixaY, 260, 160, 20, 20);

        desenharTextoCentralizado(g2, "Pontos: " + pontos, 28, caixaY + 55, new Color(90, 60, 20));
        desenharTextoCentralizado(g2, "Recorde: " + recorde, 28, caixaY + 100, new Color(90, 60, 20));
        if (novoRecorde) {
            desenharTextoCentralizado(g2, "NOVO RECORDE!", 18, caixaY + 140, new Color(220, 60, 40));
        }

        if (tempoFimDeJogo > 0.6) {
            desenharTextoCentralizado(g2, "ESPAÇO ou clique para reiniciar", 18, 430, Color.WHITE);
        }
    }

    private void desenharTextoCentralizado(Graphics2D g2, String texto, int tamanho, int y, Color cor) {
        g2.setFont(new Font("Helvetica", Font.BOLD, tamanho));
        FontMetrics metricas = g2.getFontMetrics();
        int x = (largura - metricas.stringWidth(texto)) / 2;

        g2.setColor(new Color(0, 0, 0, 140));
        g2.drawString(texto, x + 3, y + 3);
        g2.setColor(cor);
        g2.drawString(texto, x, y);
    }
}

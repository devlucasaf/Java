package games.arcade.flappybird;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

public class Cano {

    public static final double  LARGURA = 80;
    public static final double  ABERTURA = 170;

    private double              x;
    private final double        centroAbertura;
    private boolean             pontuado = false;

    public Cano(double x, double centroAbertura) {
        this.x = x;
        this.centroAbertura = centroAbertura;
    }

    public void atualizar(double dt, double velocidade) {
        x -= velocidade * dt;
    }

    public boolean colide(Passaro passaro, double chao) {
        return circuloIntersectaRetangulo(passaro, x, 0, LARGURA, getTopoAbertura())
                || circuloIntersectaRetangulo(passaro, x, getBaseAbertura(), LARGURA, chao - getBaseAbertura());
    }

    private boolean circuloIntersectaRetangulo(Passaro passaro, double rx, double ry, double largura, double altura) {
        if (altura <= 0) {
            return false;
        }

        double pertoX = Math.max(rx, Math.min(passaro.getX(), rx + largura));
        double pertoY = Math.max(ry, Math.min(passaro.getY(), ry + altura));
        double dx = passaro.getX() - pertoX;
        double dy = passaro.getY() - pertoY;
        return dx * dx + dy * dy < passaro.getRaio() * passaro.getRaio();
    }

    public boolean foiUltrapassado(Passaro passaro) {
        return x + LARGURA < passaro.getX() - passaro.getRaio();
    }

    public boolean estaForaDaTela() {
        return x + LARGURA < 0;
    }

    // --- DESENHO ---

    public void desenhar(Graphics2D g2, double chao) {
        desenharTubo(g2, 0, getTopoAbertura(), true);
        desenharTubo(g2, getBaseAbertura(), chao - getBaseAbertura(), false);
    }

    private void desenharTubo(Graphics2D g2, double topo, double altura, boolean bocaEmBaixo) {
        int xi = (int) x;
        int largura = (int) LARGURA;
        Color claro = new Color(120, 210, 70);
        Color escuro = new Color(50, 130, 30);

        g2.setPaint(new GradientPaint(xi, 0, claro, xi + largura, 0, escuro));
        g2.fillRect(xi, (int) topo, largura, (int) altura);
        g2.setColor(new Color(30, 80, 20));
        g2.drawRect(xi, (int) topo, largura, (int) altura);

        int alturaBoca = 26;
        int yBoca = bocaEmBaixo ? (int) (topo + altura) - alturaBoca : (int) topo;
        g2.setPaint(new GradientPaint(xi - 6, 0, claro, xi + largura + 6, 0, escuro));
        g2.fillRect(xi - 6, yBoca, largura + 12, alturaBoca);
        g2.setColor(new Color(30, 80, 20));
        g2.drawRect(xi - 6, yBoca, largura + 12, alturaBoca);

        g2.setColor(new Color(255, 255, 255, 60));
        g2.fillRect(xi + 8, (int) topo, 8, (int) altura);
    }

    public double getX() {
        return x;
    }

    public double getTopoAbertura() {
        return centroAbertura - ABERTURA / 2;
    }

    public double getBaseAbertura() {
        return centroAbertura + ABERTURA / 2;
    }

    public boolean isPontuado() {
        return pontuado;
    }

    public void setPontuado(boolean pontuado) {
        this.pontuado = pontuado;
    }
}

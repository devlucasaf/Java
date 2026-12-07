package games.arcade.flappybird;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

public class Passaro {

    public static final double  GRAVIDADE = 1500;
    public static final double  IMPULSO = -460;
    public static final double  VELOCIDADE_MAXIMA = 900;

    private final double        x;
    private final double        raio = 16;
    private double              y;
    private double              velocidadeY;
    private double              faseAsa;

    public Passaro(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void reiniciar(double y) {
        this.y = y;
        this.velocidadeY = 0;
        this.faseAsa = 0;
    }

    public void bater() {
        velocidadeY = IMPULSO;
    }

    public void atualizar(double dt) {
        velocidadeY = Math.min(velocidadeY + GRAVIDADE * dt, VELOCIDADE_MAXIMA);
        y += velocidadeY * dt;
        faseAsa += dt * (velocidadeY < 0 ? 22 : 10);
    }

    public void flutuar(double tempo, double centroY) {
        y = centroY + Math.sin(tempo * 4) * 8;
        velocidadeY = 0;
        faseAsa = tempo * 10;
    }

    public boolean colideComLimites(double teto, double chao) {
        return y - raio <= teto || y + raio >= chao;
    }

    public void limitarAoChao(double chao) {
        if (y + raio > chao) {
            y = chao - raio;
            velocidadeY = 0;
        }
    }

    /** Ângulo em radianos: inclina para cima ao subir e mergulha ao cair. */
    public double getAngulo() {
        double proporcao = velocidadeY / VELOCIDADE_MAXIMA;
        double graus = proporcao < 0 ? Math.max(-25, proporcao * 60) : Math.min(90, proporcao * 110);
        return Math.toRadians(graus);
    }

    // --- DESENHO ---

    public void desenhar(Graphics2D g2) {
        AffineTransform original = g2.getTransform();
        g2.translate(x, y);
        g2.rotate(getAngulo());

        g2.setColor(new Color(250, 210, 40));
        g2.fill(new Ellipse2D.Double(-raio - 2, -raio + 2, raio * 2 + 4, raio * 2 - 4));
        g2.setColor(new Color(255, 240, 170));
        g2.fill(new Ellipse2D.Double(-raio + 4, 0, raio * 1.4, raio * 0.8));

        double batida = Math.sin(faseAsa) * 6;
        g2.setColor(new Color(240, 170, 20));
        g2.fill(new Ellipse2D.Double(-raio - 4, -4 + batida, 18, 11));

        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Double(4, -raio + 3, 12, 12));
        g2.setColor(Color.BLACK);
        g2.fill(new Ellipse2D.Double(10, -raio + 6, 5, 6));

        Path2D bico = new Path2D.Double();
        bico.moveTo(raio - 2, -2);
        bico.lineTo(raio + 12, 3);
        bico.lineTo(raio - 2, 8);
        bico.closePath();
        g2.setColor(new Color(240, 90, 30));
        g2.fill(bico);

        g2.setColor(new Color(120, 80, 0));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new Ellipse2D.Double(-raio - 2, -raio + 2, raio * 2 + 4, raio * 2 - 4));

        g2.setTransform(original);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getRaio() {
        return raio;
    }

    public double getVelocidadeY() {
        return velocidadeY;
    }
}

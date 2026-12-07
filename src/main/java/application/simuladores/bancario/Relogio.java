package application.simuladores.bancario;

import java.util.concurrent.TimeUnit;

public class Relogio {

    private final int   msPorMinuto;
    private long        inicioNanos;

    public Relogio(int msPorMinuto) {
        if (msPorMinuto <= 0) {
            throw new IllegalArgumentException("A escala de tempo deve ser maior que zero");
        }

        this.msPorMinuto = msPorMinuto;
    }

    public void iniciar() {
        inicioNanos = System.nanoTime();
    }

    public double minutoAtual() {
        return (System.nanoTime() - inicioNanos) / (msPorMinuto * 1_000_000.0);
    }

    public void dormir(double minutos) throws InterruptedException {
        if (minutos <= 0) {
            return;
        }

        TimeUnit.NANOSECONDS.sleep((long) (minutos * msPorMinuto * 1_000_000));
    }

    public void dormirAte(double minuto) throws InterruptedException {
        dormir(minuto - minutoAtual());
    }

    public static String formatarHorario(int aberturaHora, double minuto) {
        int total = (int) Math.round(minuto);
        return String.format("%02d:%02d", aberturaHora + total / 60, total % 60);
    }
}

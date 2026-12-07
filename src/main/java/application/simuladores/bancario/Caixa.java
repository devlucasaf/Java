package application.simuladores.bancario;

import java.util.concurrent.BlockingQueue;

public class Caixa implements Runnable {

    private final int                       numero;
    private final BlockingQueue<ItemFila>   fila;
    private final Relogio                   relogio;
    private final Estatisticas              estatisticas;
    private final int                       fimExpediente;

    public Caixa(int numero, BlockingQueue<ItemFila> fila, Relogio relogio,
                 Estatisticas estatisticas, int fimExpediente) {
        this.numero = numero;
        this.fila = fila;
        this.relogio = relogio;
        this.estatisticas = estatisticas;
        this.fimExpediente = fimExpediente;
    }

    @Override
    public void run() {
        try {
            while (true) {
                switch (fila.take()) {
                    case FimDoExpediente fim -> {
                        return;
                    }
                    case Cliente cliente -> atender(cliente);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void atender(Cliente cliente) throws InterruptedException {
        double inicio = relogio.minutoAtual();
        double espera = Math.max(0, inicio - cliente.chegadaMinuto());
        estatisticas.registrarAtendimento(numero, cliente, espera, inicio >= fimExpediente);
        relogio.dormir(cliente.duracaoAtendimento());
    }
}

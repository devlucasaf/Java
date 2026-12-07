package application.simuladores.bancario;

import java.util.Random;
import java.util.concurrent.BlockingQueue;

public class GeradorClientes implements Runnable {

    private final ConfiguracaoSimulacao     config;
    private final BlockingQueue<ItemFila>   fila;
    private final Relogio                   relogio;
    private final Estatisticas              estatisticas;
    private final Random                    random;

    public GeradorClientes(ConfiguracaoSimulacao config, BlockingQueue<ItemFila> fila,
               Relogio relogio, Estatisticas estatisticas) {
        this.config = config;
        this.fila = fila;
        this.relogio = relogio;
        this.estatisticas = estatisticas;
        this.random = new Random(config.semente());
    }

    @Override
    public void run() {
        try {
            long senha = 1;
            double proximaChegada = intervaloExponencial();

            while (proximaChegada < config.duracaoExpediente()) {
                relogio.dormirAte(proximaChegada);

                Cliente cliente = new Cliente(senha++, sortearTipo(), relogio.minutoAtual(), sortearDuracao());
                fila.put(cliente);
                estatisticas.registrarChegada(fila.size());

                proximaChegada += intervaloExponencial();
            }

            relogio.dormirAte(config.duracaoExpediente());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            encerrarCaixas();
        }
    }

    // --- POISON PILLS: UMA POR CAIXA, ORDENADAS DEPOIS DE TODOS OS CLIENTES ---
    private void encerrarCaixas() {
        for (int i = 0; i < config.numeroCaixas(); i++) {
            fila.offer(new FimDoExpediente());
        }
    }

    private double intervaloExponencial() {
        return -config.intervaloMedioChegada() * Math.log(1 - random.nextDouble());
    }

    private TipoCliente sortearTipo() {
        double sorteio = random.nextDouble();
        if (sorteio < config.probabilidadeIdoso()) {
            return TipoCliente.IDOSO;
        }

        if (sorteio < config.probabilidadeIdoso() + config.probabilidadeGestante()) {
            return TipoCliente.GESTANTE;
        }

        return TipoCliente.COMUM;
    }

    private int sortearDuracao() {
        return config.atendimentoMinimo() + random.nextInt(config.atendimentoMaximo() - config.atendimentoMinimo() + 1);
    }
}

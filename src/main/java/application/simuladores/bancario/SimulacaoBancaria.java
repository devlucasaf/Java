package application.simuladores.bancario;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;

public class SimulacaoBancaria {

    private final ConfiguracaoSimulacao config;

    public SimulacaoBancaria(ConfiguracaoSimulacao config) {
        this.config = config;
    }

    public ResultadoSimulacao executar() throws InterruptedException {
        BlockingQueue<ItemFila> fila = new PriorityBlockingQueue<>(64, ItemFila.ORDEM_DE_ATENDIMENTO);
        Relogio relogio = new Relogio(config.msPorMinuto());
        Estatisticas estatisticas = new Estatisticas();

        Thread gerador = new Thread(new GeradorClientes(config, fila, relogio, estatisticas), "gerador-clientes");
        List<Thread> caixas = new ArrayList<>();
        for (int i = 1; i <= config.numeroCaixas(); i++) {
            caixas.add(new Thread(new Caixa(i, fila, relogio, estatisticas, config.duracaoExpediente()), "caixa-" + i));
        }

        relogio.iniciar();
        gerador.start();
        caixas.forEach(Thread::start);

        gerador.join();
        long limiteMs = (long) config.duracaoExpediente() * config.msPorMinuto() * 4;
        for (Thread caixa : caixas) {
            caixa.join(limiteMs);
        }

        for (Thread caixa : caixas) {
            if (caixa.isAlive()) {
                caixa.interrupt();
                caixa.join(TimeUnit.SECONDS.toMillis(1));
            }
        }

        return estatisticas.consolidar(config, relogio.minutoAtual());
    }
}

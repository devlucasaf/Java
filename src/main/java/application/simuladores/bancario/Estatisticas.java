package application.simuladores.bancario;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.DoubleAccumulator;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

public class Estatisticas {

    private final LongAdder                 clientesChegados = new LongAdder();
    private final LongAdder                 atendidosComuns = new LongAdder();
    private final LongAdder                 atendidosPrioritarios = new LongAdder();
    private final LongAdder                 atendidosAposExpediente = new LongAdder();
    private final DoubleAdder               esperaComuns = new DoubleAdder();
    private final DoubleAdder               esperaPrioritarios = new DoubleAdder();
    private final DoubleAccumulator         esperaMaxima = new DoubleAccumulator(Math::max, 0);
    private final AtomicInteger             maiorFila = new AtomicInteger();
    private final Map<Integer, LongAdder>   atendimentosPorCaixa = new ConcurrentHashMap<>();
    private final Map<Integer, DoubleAdder> ocupacaoPorCaixa = new ConcurrentHashMap<>();

    public void registrarChegada(int tamanhoFila) {
        clientesChegados.increment();
        maiorFila.accumulateAndGet(tamanhoFila, Math::max);
    }

    public void registrarAtendimento(int caixa, Cliente cliente, double espera, boolean aposExpediente) {
        if (cliente.tipo().isPrioritario()) {
            atendidosPrioritarios.increment();
            esperaPrioritarios.add(espera);
        } else {
            atendidosComuns.increment();
            esperaComuns.add(espera);
        }

        if (aposExpediente) {
            atendidosAposExpediente.increment();
        }

        esperaMaxima.accumulate(espera);
        atendimentosPorCaixa.computeIfAbsent(caixa, k -> new LongAdder()).increment();
        ocupacaoPorCaixa.computeIfAbsent(caixa, k -> new DoubleAdder()).add(cliente.duracaoAtendimento());
    }

    public ResultadoSimulacao consolidar(ConfiguracaoSimulacao config, double duracaoTotal) {
        long comuns = atendidosComuns.sum();
        long prioritarios = atendidosPrioritarios.sum();
        long total = comuns + prioritarios;

        Map<Integer, Long> atendimentos = new TreeMap<>();
        Map<Integer, Double> ocupacao = new TreeMap<>();
        for (int caixa = 1; caixa <= config.numeroCaixas(); caixa++) {
            LongAdder contagem = atendimentosPorCaixa.get(caixa);
            DoubleAdder ocupado = ocupacaoPorCaixa.get(caixa);
            atendimentos.put(caixa, contagem == null ? 0 : contagem.sum());
            ocupacao.put(caixa, ocupado == null ? 0 : 100.0 * ocupado.sum() / duracaoTotal);
        }

        return new ResultadoSimulacao(
                config,
                clientesChegados.sum(),
                total,
                prioritarios,
                atendidosAposExpediente.sum(),
                total == 0 ? 0 : (esperaComuns.sum() + esperaPrioritarios.sum()) / total,
                comuns == 0 ? 0 : esperaComuns.sum() / comuns,
                prioritarios == 0 ? 0 : esperaPrioritarios.sum() / prioritarios,
                esperaMaxima.get(),
                maiorFila.get(),
                duracaoTotal,
                atendimentos,
                ocupacao
        );
    }
}

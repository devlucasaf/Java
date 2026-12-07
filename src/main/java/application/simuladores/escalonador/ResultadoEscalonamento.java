package application.simuladores.escalonador;

import java.util.Comparator;
import java.util.List;
import java.util.function.ToIntFunction;

public record ResultadoEscalonamento(String algoritmo, List<FatiaGantt> gantt, List<ResultadoProcesso> resultados) {

    public ResultadoEscalonamento {
        gantt = List.copyOf(gantt);
        resultados = resultados.stream()
                .sorted(Comparator.comparing((ResultadoProcesso r) -> r.processo().chegada())
                        .thenComparing(r -> r.processo().id()))
                .toList();
    }

    public double esperaMedia() {
        return media(ResultadoProcesso::espera);
    }

    public double retornoMedio() {
        return media(ResultadoProcesso::retorno);
    }

    public double respostaMedia() {
        return media(ResultadoProcesso::resposta);
    }

    public int tempoTotal() {
        return gantt.isEmpty() ? 0 : gantt.get(gantt.size() - 1).fim();
    }

    // --- PERCENTUAL DO TEMPO EM QUE A CPU ESTEVE EXECUTANDO ALGUM PROCESSO ---
    public double utilizacaoCpu() {
        int total = tempoTotal();
        if (total == 0) {
            return 0;
        }

        int ocupado = gantt.stream().filter(f -> !f.ociosa()).mapToInt(FatiaGantt::tamanho).sum();
        return 100.0 * ocupado / total;
    }

    // --- QUANTIDADE DE TROCAS DE CONTEXTO ENTRE PROCESSOS DIFERENTES ---
    public int trocasDeContexto() {
        int trocas = 0;
        String anterior = null;
        for (FatiaGantt fatia : gantt) {
            if (fatia.ociosa()) {
                continue;
            }

            if (anterior != null && !anterior.equals(fatia.id())) {
                trocas++;
            }
            anterior = fatia.id();
        }
        return trocas;
    }

    private double media(ToIntFunction<ResultadoProcesso> metrica) {
        return resultados.stream().mapToInt(metrica).average().orElse(0);
    }
}

package application.simuladores.escalonador;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registra a linha do tempo de um escalonamento, unindo fatias contíguas do mesmo processo.
 */
class RegistroExecucao {

    private final List<FatiaGantt>      fatias = new ArrayList<>();
    private final Map<String, Integer>  primeiraExecucao = new HashMap<>();
    private final Map<String, Integer>  termino = new HashMap<>();

    void executar(Processo processo, int inicio, int fim) {
        primeiraExecucao.putIfAbsent(processo.id(), inicio);
        adicionar(processo.id(), inicio, fim);
    }

    void ociosa(int inicio, int fim) {
        adicionar(null, inicio, fim);
    }

    void concluir(Processo processo, int instante) {
        termino.put(processo.id(), instante);
    }

    ResultadoEscalonamento gerar(String algoritmo, List<Processo> processos) {
        List<ResultadoProcesso> resultados = new ArrayList<>();
        for (Processo processo : processos) {
            Integer inicio = primeiraExecucao.get(processo.id());
            Integer fim = termino.get(processo.id());
            if (inicio == null || fim == null) {
                throw new IllegalStateException("O processo " + processo.id() + " não foi concluído");
            }

            resultados.add(new ResultadoProcesso(processo, inicio, fim));
        }
        return new ResultadoEscalonamento(algoritmo, fatias, resultados);
    }

    private void adicionar(String id, int inicio, int fim) {
        if (fim <= inicio) {
            return;
        }

        if (!fatias.isEmpty()) {
            FatiaGantt ultima = fatias.get(fatias.size() - 1);
            boolean mesmoDono = id == null ? ultima.ociosa() : id.equals(ultima.id());
            if (mesmoDono && ultima.fim() == inicio) {
                fatias.set(fatias.size() - 1, new FatiaGantt(id, ultima.inicio(), fim));
                return;
            }
        }
        fatias.add(new FatiaGantt(id, inicio, fim));
    }

    // --- ORDEM PADRÃO DE DESEMPATE: CHEGADA E DEPOIS IDENTIFICADOR ---
    static List<Processo> ordenarPorChegada(List<Processo> processos) {
        validarIdsUnicos(processos);
        return processos.stream()
                .sorted(EscalonadorNaoPreemptivo.DESEMPATE)
                .toList();
    }

    private static void validarIdsUnicos(List<Processo> processos) {
        long distintos = processos.stream().map(Processo::id).distinct().count();
        if (distintos != processos.size()) {
            throw new IllegalArgumentException("Os identificadores dos processos devem ser únicos");
        }
    }
}

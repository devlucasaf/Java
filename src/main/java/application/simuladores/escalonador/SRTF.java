package application.simuladores.escalonador;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shortest Remaining Time First: versão preemptiva do SJF, reavaliada a cada unidade de tempo.
 */
public class SRTF implements Escalonador {

    @Override
    public String nome() {
        return "SRTF";
    }

    @Override
    public ResultadoEscalonamento escalonar(List<Processo> processos) {
        List<Processo> pendentes = RegistroExecucao.ordenarPorChegada(processos);
        Map<String, Integer> restante = new HashMap<>();
        RegistroExecucao registro = new RegistroExecucao();

        int tempo = 0;
        int concluidos = 0;
        Processo atual = null;

        while (concluidos < pendentes.size()) {
            Processo escolhido = atual;
            for (Processo p : pendentes) {
                if (p.chegada() > tempo) {
                    break;
                }

                int faltam = restante.computeIfAbsent(p.id(), k -> p.duracao());
                if (faltam == 0) {
                    continue;
                }

                if (escolhido == null || faltam < restante.get(escolhido.id())) {
                    escolhido = p;
                }
            }

            if (escolhido == null) {
                int chegada = proximaChegada(pendentes, tempo);
                registro.ociosa(tempo, chegada);
                tempo = chegada;
                continue;
            }

            registro.executar(escolhido, tempo, tempo + 1);
            tempo++;
            int faltam = restante.merge(escolhido.id(), -1, Integer::sum);
            if (faltam == 0) {
                registro.concluir(escolhido, tempo);
                concluidos++;
                atual = null;
            } else {
                atual = escolhido;
            }
        }
        return registro.gerar(nome(), processos);
    }

    private static int proximaChegada(List<Processo> pendentes, int tempo) {
        for (Processo p : pendentes) {
            if (p.chegada() > tempo) {
                return p.chegada();
            }
        }
        throw new IllegalStateException("Nenhum processo restante para chegar");
    }
}

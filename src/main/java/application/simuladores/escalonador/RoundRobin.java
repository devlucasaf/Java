package application.simuladores.escalonador;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Round Robin: cada processo executa no máximo um quantum antes de voltar ao fim da fila.
 * Processos que chegam durante um quantum entram na fila antes do processo preemptado.
 */
public class RoundRobin implements Escalonador {

    private final int quantum;

    public RoundRobin(int quantum) {
        if (quantum <= 0) {
            throw new IllegalArgumentException("O quantum deve ser maior que zero");
        }

        this.quantum = quantum;
    }

    public int getQuantum() {
        return quantum;
    }

    @Override
    public String nome() {
        return "RR (q=" + quantum + ")";
    }

    @Override
    public ResultadoEscalonamento escalonar(List<Processo> processos) {
        List<Processo> pendentes = RegistroExecucao.ordenarPorChegada(processos);
        Deque<Processo> fila = new ArrayDeque<>();
        Map<String, Integer> restante = new HashMap<>();
        RegistroExecucao registro = new RegistroExecucao();

        int tempo = 0;
        int proximo = 0;

        while (true) {
            while (proximo < pendentes.size() && pendentes.get(proximo).chegada() <= tempo) {
                Processo chegou = pendentes.get(proximo++);
                restante.put(chegou.id(), chegou.duracao());
                fila.addLast(chegou);
            }

            if (fila.isEmpty()) {
                if (proximo >= pendentes.size()) {
                    break;
                }

                int chegada = pendentes.get(proximo).chegada();
                registro.ociosa(tempo, chegada);
                tempo = chegada;
                continue;
            }

            Processo atual = fila.pollFirst();
            int fatia = Math.min(quantum, restante.get(atual.id()));
            registro.executar(atual, tempo, tempo + fatia);
            tempo += fatia;
            int faltam = restante.merge(atual.id(), -fatia, Integer::sum);

            while (proximo < pendentes.size() && pendentes.get(proximo).chegada() <= tempo) {
                Processo chegou = pendentes.get(proximo++);
                restante.put(chegou.id(), chegou.duracao());
                fila.addLast(chegou);
            }

            if (faltam == 0) {
                registro.concluir(atual, tempo);
            } else {
                fila.addLast(atual);
            }
        }
        return registro.gerar(nome(), processos);
    }
}

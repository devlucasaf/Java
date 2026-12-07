package application.simuladores.escalonador;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Base para algoritmos não preemptivos: uma vez escolhido, o processo executa até terminar.
 */
public abstract class EscalonadorNaoPreemptivo implements Escalonador {

    static final Comparator<Processo> DESEMPATE = Comparator
            .comparingInt(Processo::chegada)
            .thenComparing(Processo::id);

    // --- CRITÉRIO DE ESCOLHA ENTRE OS PROCESSOS PRONTOS ---
    protected abstract Comparator<Processo> criterio();

    @Override
    public ResultadoEscalonamento escalonar(List<Processo> processos) {
        List<Processo> pendentes = RegistroExecucao.ordenarPorChegada(processos);
        PriorityQueue<Processo> prontos = new PriorityQueue<>(criterio().thenComparing(DESEMPATE));
        RegistroExecucao registro = new RegistroExecucao();

        int tempo = 0;
        int proximo = 0;

        while (proximo < pendentes.size() || !prontos.isEmpty()) {
            while (proximo < pendentes.size() && pendentes.get(proximo).chegada() <= tempo) {
                prontos.add(pendentes.get(proximo++));
            }

            if (prontos.isEmpty()) {
                int chegada = pendentes.get(proximo).chegada();
                registro.ociosa(tempo, chegada);
                tempo = chegada;
                continue;
            }

            Processo atual = prontos.poll();
            registro.executar(atual, tempo, tempo + atual.duracao());
            tempo += atual.duracao();
            registro.concluir(atual, tempo);
        }
        return registro.gerar(nome(), processos);
    }
}

package application.simuladores.escalonador;

import java.util.Comparator;

/**
 * First-Come, First-Served: atende os processos na ordem de chegada.
 */
public class FCFS extends EscalonadorNaoPreemptivo {

    @Override
    public String nome() {
        return "FCFS";
    }

    @Override
    protected Comparator<Processo> criterio() {
        return Comparator.comparingInt(Processo::chegada);
    }
}

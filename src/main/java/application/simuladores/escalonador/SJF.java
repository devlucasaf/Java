package application.simuladores.escalonador;

import java.util.Comparator;

/**
 * Shortest Job First (não preemptivo): escolhe o processo pronto de menor duração.
 */
public class SJF extends EscalonadorNaoPreemptivo {

    @Override
    public String nome() {
        return "SJF";
    }

    @Override
    protected Comparator<Processo> criterio() {
        return Comparator.comparingInt(Processo::duracao);
    }
}

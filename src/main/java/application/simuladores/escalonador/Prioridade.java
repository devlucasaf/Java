package application.simuladores.escalonador;

import java.util.Comparator;

/**
 * Prioridade (não preemptivo): menor número significa maior prioridade.
 */
public class Prioridade extends EscalonadorNaoPreemptivo {

    @Override
    public String nome() {
        return "Prioridade";
    }

    @Override
    protected Comparator<Processo> criterio() {
        return Comparator.comparingInt(Processo::prioridade);
    }
}

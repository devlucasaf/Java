package application.simuladores.escalonador;

import java.util.List;

public interface Escalonador {

    String nome();

    ResultadoEscalonamento escalonar(List<Processo> processos);
}

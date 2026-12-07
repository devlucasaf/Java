package application.simuladores.escalonador;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimuladorEscalonador {

    private static final long SEMENTE = 42L;

    public static void main(String[] args) {
        List<Escalonador> algoritmos = List.of(
                new FCFS(),
                new SJF(),
                new SRTF(),
                new Prioridade(),
                new RoundRobin(2),
                new RoundRobin(4)
        );

        executar("CARGA FIXA DE EXEMPLO", cargaFixa(), algoritmos);
        executar("CARGA ALEATÓRIA (semente " + SEMENTE + ")", cargaAleatoria(8, SEMENTE), algoritmos);
    }

    private static void executar(String titulo, List<Processo> processos, List<Escalonador> algoritmos) {
        RelatorioEscalonamento.imprimirCargaDeTrabalho(titulo, processos);

        List<ResultadoEscalonamento> resultados = new ArrayList<>();
        for (Escalonador escalonador : algoritmos) {
            ResultadoEscalonamento resultado = escalonador.escalonar(processos);
            resultados.add(resultado);
            RelatorioEscalonamento.imprimirCompleto(resultado);
        }
        RelatorioEscalonamento.imprimirComparacao(resultados);
    }

    // --- CARGA CLÁSSICA DE LIVRO-TEXTO, COM UM INTERVALO OCIOSO NO FINAL ---
    private static List<Processo> cargaFixa() {
        return List.of(
                new Processo("P1", 0, 7, 3),
                new Processo("P2", 2, 4, 1),
                new Processo("P3", 4, 1, 4),
                new Processo("P4", 5, 4, 2),
                new Processo("P5", 6, 3, 5),
                new Processo("P6", 22, 2, 1)
        );
    }

    private static List<Processo> cargaAleatoria(int quantidade, long semente) {
        Random random = new Random(semente);
        List<Processo> processos = new ArrayList<>();
        int chegada = 0;
        for (int i = 1; i <= quantidade; i++) {
            processos.add(new Processo("P" + i, chegada, 1 + random.nextInt(9), 1 + random.nextInt(5)));
            chegada += random.nextInt(5);
        }
        return processos;
    }
}

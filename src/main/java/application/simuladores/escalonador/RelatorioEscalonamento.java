package application.simuladores.escalonador;

import java.util.ArrayList;
import java.util.List;

/**
 * Formata os resultados dos escalonadores em texto: diagrama de Gantt, tabela por processo e comparativo.
 */
public final class RelatorioEscalonamento {

    private static final int LARGURA_MAXIMA = 100;

    private RelatorioEscalonamento() {
    }

    public static void imprimirCargaDeTrabalho(String titulo, List<Processo> processos) {
        System.out.println("\n========================================");
        System.out.println("   " + titulo);
        System.out.println("========================================");
        System.out.printf("%-6s %8s %8s %11s%n", "Proc.", "Chegada", "Duração", "Prioridade");
        for (Processo p : processos) {
            System.out.printf("%-6s %8d %8d %11d%n", p.id(), p.chegada(), p.duracao(), p.prioridade());
        }
    }

    public static void imprimirCompleto(ResultadoEscalonamento resultado) {
        System.out.println("\n--- " + resultado.algoritmo() + " ---");
        imprimirGantt(resultado);
        imprimirTabela(resultado);
    }

    // --- DIAGRAMA DE GANTT EM ASCII, QUEBRANDO EM VÁRIAS LINHAS SE NECESSÁRIO ---
    public static void imprimirGantt(ResultadoEscalonamento resultado) {
        List<FatiaGantt> fatias = resultado.gantt();
        if (fatias.isEmpty()) {
            System.out.println("(nenhuma execução)");
            return;
        }

        int escala = Math.max(1, Math.min(4, (LARGURA_MAXIMA * 3 / 4) / Math.max(1, resultado.tempoTotal())));

        StringBuilder borda = new StringBuilder();
        StringBuilder barra = new StringBuilder();
        StringBuilder tempos = new StringBuilder();

        for (FatiaGantt fatia : fatias) {
            int largura = Math.max(fatia.tamanho() * escala,
                    Math.max(fatia.rotulo().length() + 2, String.valueOf(fatia.fim()).length() + 1));

            if (barra.length() + largura + 1 > LARGURA_MAXIMA && barra.length() > 0) {
                emitirLinha(borda, barra, tempos, fatia.inicio());
                borda.setLength(0);
                barra.setLength(0);
                tempos.setLength(0);
            }

            borda.append('+').append("-".repeat(largura));
            barra.append('|').append(centralizar(fatia.rotulo(), largura));
            escreverEm(tempos, barra.length() - largura - 1, String.valueOf(fatia.inicio()));
        }
        emitirLinha(borda, barra, tempos, resultado.tempoTotal());
    }

    public static void imprimirTabela(ResultadoEscalonamento resultado) {
        System.out.printf("%-6s %8s %8s %11s %8s %8s %8s %9s%n",
                "Proc.", "Chegada", "Duração", "Prioridade", "Término", "Espera", "Retorno", "Resposta");
        for (ResultadoProcesso r : resultado.resultados()) {
            Processo p = r.processo();
            System.out.printf("%-6s %8d %8d %11d %8d %8d %8d %9d%n",
                    p.id(), p.chegada(), p.duracao(), p.prioridade(),
                    r.termino(), r.espera(), r.retorno(), r.resposta());
        }
        System.out.printf("%-47s %8.2f %8.2f %9.2f%n", "Médias:",
                resultado.esperaMedia(), resultado.retornoMedio(), resultado.respostaMedia());
        System.out.printf("Utilização da CPU: %.1f%% | Trocas de contexto: %d%n",
                resultado.utilizacaoCpu(), resultado.trocasDeContexto());
    }

    public static void imprimirComparacao(List<ResultadoEscalonamento> resultados) {
        System.out.println("\n--- COMPARATIVO ENTRE ALGORITMOS ---");
        String formatoCabecalho = "%-12s %10s %10s %10s %8s %8s%n";
        String formatoLinha = "%-12s %10.2f %10.2f %10.2f %7.1f%% %8d%n";
        System.out.printf(formatoCabecalho, "Algoritmo", "Espera", "Retorno", "Resposta", "CPU", "Trocas");
        System.out.println("-".repeat(63));
        for (ResultadoEscalonamento r : resultados) {
            System.out.printf(formatoLinha, r.algoritmo(), r.esperaMedia(), r.retornoMedio(),
                    r.respostaMedia(), r.utilizacaoCpu(), r.trocasDeContexto());
        }

        List<String> destaques = new ArrayList<>();
        destaques.add("Menor espera média:   " + melhor(resultados, ResultadoEscalonamento::esperaMedia));
        destaques.add("Menor retorno médio:  " + melhor(resultados, ResultadoEscalonamento::retornoMedio));
        destaques.add("Menor resposta média: " + melhor(resultados, ResultadoEscalonamento::respostaMedia));
        System.out.println("-".repeat(63));
        destaques.forEach(System.out::println);
    }

    private static String melhor(List<ResultadoEscalonamento> resultados,
                                 java.util.function.ToDoubleFunction<ResultadoEscalonamento> metrica) {
        double minimo = resultados.stream().mapToDouble(metrica).min().orElse(0);
        return String.join(", ", resultados.stream()
                .filter(r -> Math.abs(metrica.applyAsDouble(r) - minimo) < 1e-9)
                .map(ResultadoEscalonamento::algoritmo)
                .toList()) + String.format(" (%.2f)", minimo);
    }

    private static void emitirLinha(StringBuilder borda, StringBuilder barra, StringBuilder tempos, int fim) {
        borda.append('+');
        barra.append('|');
        escreverEm(tempos, barra.length() - 1, String.valueOf(fim));
        System.out.println(borda);
        System.out.println(barra);
        System.out.println(borda);
        System.out.println(tempos);
    }

    private static void escreverEm(StringBuilder linha, int posicao, String texto) {
        while (linha.length() < posicao) {
            linha.append(' ');
        }

        if (linha.length() > posicao) {
            return;
        }

        linha.append(texto);
    }

    private static String centralizar(String texto, int largura) {
        int esquerda = (largura - texto.length()) / 2;
        int direita = largura - texto.length() - esquerda;
        return " ".repeat(Math.max(0, esquerda)) + texto + " ".repeat(Math.max(0, direita));
    }
}

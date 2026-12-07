package application.simuladores.bancario;

import java.util.Map;

public record ResultadoSimulacao(
        ConfiguracaoSimulacao   config,
        long                    clientesChegados,
        long                    clientesAtendidos,
        long                    prioritariosAtendidos,
        long                    atendidosAposExpediente,
        double                  esperaMedia,
        double                  esperaMediaComuns,
        double                  esperaMediaPrioritarios,
        double                  esperaMaxima,
        int                     maiorFila,
        double                  duracaoTotal,
        Map<Integer, Long>      atendimentosPorCaixa,
        Map<Integer, Double>    ocupacaoPorCaixa
) {

    public ResultadoSimulacao {
        atendimentosPorCaixa = Map.copyOf(atendimentosPorCaixa);
        ocupacaoPorCaixa = Map.copyOf(ocupacaoPorCaixa);
    }

    public double ocupacaoMedia() {
        return ocupacaoPorCaixa.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    public double horasExtras() {
        return Math.max(0, duracaoTotal - config.duracaoExpediente());
    }

    public void imprimir() {
        int abertura = config.horaAbertura();
        System.out.println("\n========================================");
        System.out.printf("   RELATÓRIO - %d CAIXA(S)%n", config.numeroCaixas());
        System.out.println("========================================");
        System.out.printf("Expediente: %s às %s | Último atendimento encerrado às %s%n",
                Relogio.formatarHorario(abertura, 0),
                Relogio.formatarHorario(abertura, config.duracaoExpediente()),
                Relogio.formatarHorario(abertura, duracaoTotal));
        System.out.printf("Clientes chegados: %d | Atendidos: %d (prioritários: %d) | Após o expediente: %d%n",
                clientesChegados, clientesAtendidos, prioritariosAtendidos, atendidosAposExpediente);
        System.out.printf("Espera média: %.1f min (comuns: %.1f | prioritários: %.1f) | Espera máxima: %.1f min%n",
                esperaMedia, esperaMediaComuns, esperaMediaPrioritarios, esperaMaxima);
        System.out.printf("Maior fila registrada: %d clientes%n", maiorFila);

        System.out.printf("%-8s %13s %10s%n", "Caixa", "Atendimentos", "Ocupação");
        for (int caixa = 1; caixa <= config.numeroCaixas(); caixa++) {
            System.out.printf("%-8s %13d %9.1f%%%n", "Caixa " + caixa,
                    atendimentosPorCaixa.getOrDefault(caixa, 0L),
                    ocupacaoPorCaixa.getOrDefault(caixa, 0.0));
        }
        System.out.printf("Ocupação média dos caixas: %.1f%%%n", ocupacaoMedia());
    }
}

package application.simuladores.bancario;

public record ConfiguracaoSimulacao(
        int     numeroCaixas,
        int     duracaoExpediente,
        double  intervaloMedioChegada,
        int     atendimentoMinimo,
        int     atendimentoMaximo,
        double  probabilidadeIdoso,
        double  probabilidadeGestante,
        int     msPorMinuto,
        int     horaAbertura,
        long    semente
) {

    public ConfiguracaoSimulacao {
        if (numeroCaixas <= 0) {
            throw new IllegalArgumentException("Deve haver pelo menos um caixa");
        }

        if (duracaoExpediente <= 0 || intervaloMedioChegada <= 0) {
            throw new IllegalArgumentException("Expediente e intervalo de chegada devem ser positivos");
        }

        if (atendimentoMinimo <= 0 || atendimentoMaximo < atendimentoMinimo) {
            throw new IllegalArgumentException("Faixa de duração de atendimento inválida");
        }

        if (probabilidadeIdoso < 0 || probabilidadeGestante < 0 || probabilidadeIdoso + probabilidadeGestante > 1) {
            throw new IllegalArgumentException("Probabilidades de clientes prioritários inválidas");
        }
    }

    public ConfiguracaoSimulacao comCaixas(int caixas) {
        return new ConfiguracaoSimulacao(caixas, duracaoExpediente, intervaloMedioChegada, atendimentoMinimo,
                atendimentoMaximo, probabilidadeIdoso, probabilidadeGestante, msPorMinuto, horaAbertura, semente);
    }
}

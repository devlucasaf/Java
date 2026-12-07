package application.simuladores.bancario;

import java.util.ArrayList;
import java.util.List;

public class SimuladorBancario {

    public static void main(String[] args) throws InterruptedException {
        ConfiguracaoSimulacao base = new ConfiguracaoSimulacao(
                2,
                360,
                2.5,
                3,
                10,
                0.10,
                0.05,
                20,
                10,
                2026L
        );

        System.out.println("========================================");
        System.out.println("   SIMULAÇÃO DE FILA BANCÁRIA");
        System.out.println("========================================");
        System.out.printf("Expediente de %d min | chegada média a cada %.1f min | atendimento de %d a %d min%n",
                base.duracaoExpediente(), base.intervaloMedioChegada(), base.atendimentoMinimo(), base.atendimentoMaximo());
        System.out.printf("Escala: 1 min simulado = %d ms | semente = %d%n", base.msPorMinuto(), base.semente());

        List<ResultadoSimulacao> resultados = new ArrayList<>();
        for (int caixas = 2; caixas <= 4; caixas++) {
            System.out.printf("%nSimulando com %d caixa(s)...%n", caixas);
            ResultadoSimulacao resultado = new SimulacaoBancaria(base.comCaixas(caixas)).executar();
            resultado.imprimir();
            resultados.add(resultado);
        }

        imprimirComparativo(resultados);
    }

    private static void imprimirComparativo(List<ResultadoSimulacao> resultados) {
        System.out.println("\n========================================");
        System.out.println("   COMPARATIVO ENTRE CENÁRIOS");
        System.out.println("========================================");
        System.out.printf("%-7s %10s %10s %10s %10s %9s %10s %11s%n",
                "Caixas", "Atendidos", "Esp.média", "Esp.prior", "Esp.máx", "M.fila", "Ocupação", "Hora extra");
        for (ResultadoSimulacao r : resultados) {
            System.out.printf("%-7d %10d %9.1fm %9.1fm %9.1fm %9d %9.1f%% %10.0fm%n",
                    r.config().numeroCaixas(), r.clientesAtendidos(), r.esperaMedia(), r.esperaMediaPrioritarios(),
                    r.esperaMaxima(), r.maiorFila(), r.ocupacaoMedia(), r.horasExtras());
        }
    }
}

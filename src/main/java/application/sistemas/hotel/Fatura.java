package application.sistemas.hotel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record Fatura(Reserva reserva, double diarias, double consumos, double taxaServico,
                     Pagamento pagamento, LocalDateTime emissao) {

    public static final double TAXA_SERVICO = 0.10;

    // --- CALCULA OS VALORES DA FATURA SEM PAGAMENTO (USADO NA PRÉVIA E NO CHECK-OUT) ---
    public static Fatura previa(Reserva reserva) {
        double diarias = reserva.valorDiarias();
        double consumos = reserva.totalConsumos();
        double taxa = arredondar((diarias + consumos) * TAXA_SERVICO);
        return new Fatura(reserva, diarias, consumos, taxa, null, LocalDateTime.now());
    }

    public Fatura comPagamento(Pagamento pagamento) {
        return new Fatura(reserva, diarias, consumos, taxaServico, pagamento, emissao);
    }

    public double subtotal() {
        return diarias + consumos;
    }

    public double total() {
        return arredondar(subtotal() + taxaServico);
    }

    public void imprimir() {
        System.out.println("\n========================================");
        System.out.printf("   FATURA - RESERVA #%d%n", reserva.getId());
        System.out.println("========================================");
        System.out.println("Hóspede: " + reserva.getHospede().getNome() + " (CPF " + reserva.getHospede().getCpf() + ")");
        System.out.printf("Quarto %d - %s%n", reserva.getQuarto().getNumero(), reserva.getQuarto().getTipo().getDescricao());
        System.out.printf("%-38s R$ %10.2f%n", String.format("Diárias (%d x R$ %.2f):",
                reserva.getNoites(), reserva.getQuarto().getDiaria()), diarias);

        if (!reserva.getConsumos().isEmpty()) {
            System.out.println("Consumos:");
            for (Consumo consumo : reserva.getConsumos()) {
                System.out.println("  " + consumo);
            }
        }

        System.out.printf("%-38s R$ %10.2f%n", "Total de consumos:", consumos);
        System.out.printf("%-38s R$ %10.2f%n", "Subtotal:", subtotal());
        System.out.printf("%-38s R$ %10.2f%n", String.format("Taxa de serviço (%.0f%%):", TAXA_SERVICO * 100), taxaServico);
        System.out.printf("%-38s R$ %10.2f%n", "TOTAL:", total());

        if (pagamento != null) {
            System.out.println("Pagamento: " + pagamento.descricao());
            System.out.println("Emitida em: " + emissao.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        }
    }

    private static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}

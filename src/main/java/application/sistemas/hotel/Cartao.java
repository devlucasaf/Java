package application.sistemas.hotel;

public record Cartao(double valor, String ultimosDigitos, boolean credito, int parcelas) implements Pagamento {

    public Cartao {
        Pagamento.validarValor(valor);
        if (ultimosDigitos == null || !ultimosDigitos.matches("\\d{4}")) {
            throw new IllegalArgumentException("Informe os 4 últimos dígitos do cartão");
        }

        if (parcelas < 1 || parcelas > 12 || (!credito && parcelas != 1)) {
            throw new IllegalArgumentException("Parcelamento inválido (débito: 1x; crédito: 1 a 12x)");
        }
    }

    public double valorParcela() {
        return valor / parcelas;
    }

    @Override
    public String descricao() {
        return String.format("%s final %s | %dx de R$ %.2f",
                credito ? "Crédito" : "Débito", ultimosDigitos, parcelas, valorParcela());
    }
}

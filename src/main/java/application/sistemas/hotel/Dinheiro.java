package application.sistemas.hotel;

public record Dinheiro(double valor, double valorRecebido) implements Pagamento {

        public Dinheiro {
        Pagamento.validarValor(valor);
        if (valorRecebido + 1e-9 < valor) {
            throw new IllegalArgumentException(String.format(
                    "Valor recebido (R$ %.2f) é menor que o total (R$ %.2f)", valorRecebido, valor));
        }
    }

    public double troco() {
        return valorRecebido - valor;
    }

    @Override
    public String descricao() {
        return String.format("Dinheiro | recebido R$ %.2f | troco R$ %.2f", valorRecebido, troco());
    }
}
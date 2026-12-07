package application.sistemas.hotel;

/**
 * Formas de pagamento aceitas no check-out.
 */
public sealed interface Pagamento permits Pagamento.Pix, Pagamento.Cartao, Pagamento.Dinheiro {

    double valor();

    String descricao();

    default String forma() {
        return switch (this) {
            case Pix p -> "PIX";
            case Cartao c -> c.credito() ? "Cartão de crédito" : "Cartão de débito";
            case Dinheiro d -> "Dinheiro";
        };
    }

    record Pix(double valor, String chave) implements Pagamento {

        public Pix {
            validarValor(valor);
            if (chave == null || chave.isBlank()) {
                throw new IllegalArgumentException("A chave PIX não pode ser vazia");
            }
        }

        @Override
        public String descricao() {
            return String.format("PIX de R$ %.2f para a chave %s", valor, chave);
        }
    }

    record Cartao(double valor, String ultimosDigitos, boolean credito, int parcelas) implements Pagamento {

        public Cartao {
            validarValor(valor);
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

    record Dinheiro(double valor, double valorRecebido) implements Pagamento {

        public Dinheiro {
            validarValor(valor);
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

    private static void validarValor(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do pagamento deve ser maior que zero");
        }
    }
}

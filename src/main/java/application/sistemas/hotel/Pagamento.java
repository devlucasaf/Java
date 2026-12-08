package application.sistemas.hotel;

public sealed interface Pagamento permits Pix, Cartao, Dinheiro {

    double valor();

    String descricao();

    default String forma() {
        return switch (this) {
            case Pix pix -> "PIX";
            case Cartao cartao -> cartao.credito() ? "Cartão de crédito" : "Cartão de débito";
            case Dinheiro dinheiro -> "Dinheiro";
        };
    }

    static void validarValor(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do pagamento deve ser maior que zero");
        }
    }
}

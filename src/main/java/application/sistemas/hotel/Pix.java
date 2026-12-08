package application.sistemas.hotel;

public record Pix(double valor, String chave) implements Pagamento {

    public Pix {
        Pagamento.validarValor(valor);
        if (chave == null || chave.isBlank()) {
            throw new IllegalArgumentException("A chave PIX não pode ser vazia");
        }
    }

    @Override
    public String descricao() {
        return String.format("PIX de R$ %.2f para a chave %s", valor, chave);
    }
}
package application.sistemas.hotel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record Consumo(TipoConsumo tipo, String descricao, int quantidade, double valorUnitario, LocalDateTime dataHora) {

    public Consumo {
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo de consumo não pode ser nulo");
        }

        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição do consumo não pode ser vazia");
        }

        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero");
        }

        if (valorUnitario <= 0) {
            throw new IllegalArgumentException("O valor unitário deve ser maior que zero");
        }

        if (dataHora == null) {
            dataHora = LocalDateTime.now();
        }
    }

    public double total() {
        return quantidade * valorUnitario;
    }

    @Override
    public String toString() {
        return String.format("%s | %-18s | %-28s | %2dx R$ %7.2f = R$ %8.2f",
                dataHora.format(DateTimeFormatter.ofPattern("dd/MM HH:mm")),
                tipo.getDescricao(), descricao, quantidade, valorUnitario, total());
    }
}

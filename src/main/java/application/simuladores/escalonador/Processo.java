package application.simuladores.escalonador;

public record Processo(String id, int chegada, int duracao, int prioridade) {

    public Processo {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O identificador do processo não pode ser vazio");
        }

        if (chegada < 0) {
            throw new IllegalArgumentException("O instante de chegada não pode ser negativo");
        }

        if (duracao <= 0) {
            throw new IllegalArgumentException("A duração do processo deve ser maior que zero");
        }
    }

    @Override
    public String toString() {
        return String.format("%s (chegada=%d, duração=%d, prioridade=%d)", id, chegada, duracao, prioridade);
    }
}

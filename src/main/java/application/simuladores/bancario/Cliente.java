package application.simuladores.bancario;

public record Cliente(long senha, TipoCliente tipo, double chegadaMinuto, int duracaoAtendimento) implements ItemFila {

    public Cliente {
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo do cliente não pode ser nulo");
        }

        if (duracaoAtendimento <= 0) {
            throw new IllegalArgumentException("A duração do atendimento deve ser maior que zero");
        }
    }

    @Override
    public String toString() {
        return String.format("%s%03d", tipo.isPrioritario() ? "P" : "C", senha);
    }
}

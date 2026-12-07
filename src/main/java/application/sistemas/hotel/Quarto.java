package application.sistemas.hotel;

public class Quarto {

    private final int           numero;
    private final int           andar;
    private final TipoQuarto    tipo;
    private StatusQuarto        status;

    public Quarto(int numero, TipoQuarto tipo) {
        if (numero <= 0) {
            throw new IllegalArgumentException("O número do quarto deve ser positivo");
        }

        if (tipo == null) {
            throw new IllegalArgumentException("O tipo do quarto não pode ser nulo");
        }

        this.numero = numero;
        this.andar = numero / 100;
        this.tipo = tipo;
        this.status = StatusQuarto.DISPONIVEL;
    }

    public int getNumero() {
        return numero;
    }

    public int getAndar() {
        return andar;
    }

    public TipoQuarto getTipo() {
        return tipo;
    }

    public StatusQuarto getStatus() {
        return status;
    }

    public void setStatus(StatusQuarto status) {
        if (status == null) {
            throw new IllegalArgumentException("O status não pode ser nulo");
        }

        this.status = status;
    }

    public double getDiaria() {
        return tipo.getDiaria();
    }

    @Override
    public String toString() {
        return String.format("Quarto %d | %-12s | %dº andar | até %d hóspede(s) | R$ %8.2f/noite | %s",
                numero, tipo.getDescricao(), andar, tipo.getCapacidade(), getDiaria(), status.getDescricao());
    }
}

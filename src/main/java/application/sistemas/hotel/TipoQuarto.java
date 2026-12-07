package application.sistemas.hotel;

public enum TipoQuarto {
    SOLTEIRO("Solteiro", 180.00, 1),
    CASAL("Casal", 290.00, 2),
    SUITE("Suíte", 450.00, 3),
    PRESIDENCIAL("Presidencial", 1200.00, 4);

    private final String    descricao;
    private final double    diaria;
    private final int       capacidade;

    TipoQuarto(String descricao, double diaria, int capacidade) {
        this.descricao = descricao;
        this.diaria = diaria;
        this.capacidade = capacidade;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getDiaria() {
        return diaria;
    }

    public int getCapacidade() {
        return capacidade;
    }
}

package application.simuladores.bancario;

public enum TipoCliente {
    COMUM("Comum", false),
    IDOSO("Idoso", true),
    GESTANTE("Gestante", true);

    private final String    descricao;
    private final boolean   prioritario;

    TipoCliente(String descricao, boolean prioritario) {
        this.descricao = descricao;
        this.prioritario = prioritario;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isPrioritario() {
        return prioritario;
    }
}

package application.sistemas.hotel;

public enum StatusReserva {
    CONFIRMADA("Confirmada"),
    EM_ANDAMENTO("Hospedado"),
    FINALIZADA("Finalizada"),
    CANCELADA("Cancelada");

    private final String descricao;

    StatusReserva(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}

package application.sistemas.hotel;

public enum TipoConsumo {
    FRIGOBAR("Frigobar"),
    SERVICO_DE_QUARTO("Serviço de quarto"),
    LAVANDERIA("Lavanderia");

    private final String descricao;

    TipoConsumo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}

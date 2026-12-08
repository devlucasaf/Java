package application.simuladores.urna.model;

public enum Cargo {
    DEPUTADO_FEDERAL("Deputado Federal", 4),
    SENADOR("Senador", 3),
    GOVERNADOR("Governador", 2),
    PRESIDENTE("Presidente", 2);

    private final String descricao;
    private final int numeroDigitos;

    Cargo(String descricao, int numeroDigitos) {
        this.descricao = descricao;
        this.numeroDigitos = numeroDigitos;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getNumeroDigitos() {
        return numeroDigitos;
    }
}

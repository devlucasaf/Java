package games.tabuleiro.xadrez;

public enum Cor {
    BRANCAS,
    PRETAS;

    public Cor oposta() {
        return this == BRANCAS ? PRETAS : BRANCAS;
    }

    public String nome() {
        return name().toLowerCase();
    }
}

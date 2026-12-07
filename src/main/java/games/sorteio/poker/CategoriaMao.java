package games.sorteio.poker;

public enum CategoriaMao {
    CARTA_ALTA("Carta alta"),
    PAR("Par"),
    DOIS_PARES("Dois pares"),
    TRINCA("Trinca"),
    SEQUENCIA("Sequência"),
    FLUSH("Flush"),
    FULL_HOUSE("Full house"),
    QUADRA("Quadra"),
    STRAIGHT_FLUSH("Straight flush"),
    ROYAL_STRAIGHT_FLUSH("Royal straight flush");

    private final String nome;

    CategoriaMao(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }
}

package games.tabuleiro.xadrez;

public record Peca(TipoPeca tipo, Cor cor) {

    private static final Peca[][] CACHE = new Peca[TipoPeca.values().length][Cor.values().length];

    static {
        for (TipoPeca t : TipoPeca.values()) {
            for (Cor c : Cor.values()) {
                CACHE[t.ordinal()][c.ordinal()] = new Peca(t, c);
            }
        }
    }

    public static Peca de(TipoPeca tipo, Cor cor) {
        return CACHE[tipo.ordinal()][cor.ordinal()];
    }

    public static Peca deFen(char letra) {
        return de(TipoPeca.deLetraFen(letra), Character.isUpperCase(letra) ? Cor.BRANCAS : Cor.PRETAS);
    }

    public char simbolo() {
        return tipo.simbolo(cor);
    }

    public char letraFen() {
        return cor == Cor.BRANCAS ? tipo.letraFen() : Character.toLowerCase(tipo.letraFen());
    }

    public int indice() {
        return tipo.ordinal() * 2 + cor.ordinal();
    }

    @Override
    public String toString() {
        return String.valueOf(simbolo());
    }
}

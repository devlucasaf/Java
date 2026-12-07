package games.tabuleiro.xadrez;

public enum TipoPeca {
    PEAO(100, 'P', '♙', '♟'),
    CAVALO(320, 'N', '♘', '♞'),
    BISPO(330, 'B', '♗', '♝'),
    TORRE(500, 'R', '♖', '♜'),
    DAMA(900, 'Q', '♕', '♛'),
    REI(20000, 'K', '♔', '♚');

    private final int  valor;
    private final char letraFen;
    private final char simboloBranco;
    private final char simboloPreto;

    TipoPeca(int valor, char letraFen, char simboloBranco, char simboloPreto) {
        this.valor = valor;
        this.letraFen = letraFen;
        this.simboloBranco = simboloBranco;
        this.simboloPreto = simboloPreto;
    }

    public int valor() {
        return valor;
    }

    public char letraFen() {
        return letraFen;
    }

    public char simbolo(Cor cor) {
        return cor == Cor.BRANCAS ? simboloBranco : simboloPreto;
    }

    public static TipoPeca deLetraFen(char letra) {
        char maiuscula = Character.toUpperCase(letra);
        for (TipoPeca t : values()) {
            if (t.letraFen == maiuscula) {
                return t;
            }
        }
        throw new IllegalArgumentException("Letra de peça inválida: " + letra);
    }
}

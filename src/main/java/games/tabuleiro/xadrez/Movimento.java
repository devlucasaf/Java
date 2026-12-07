package games.tabuleiro.xadrez;

public record Movimento(int origem, int destino, TipoPeca promocao, boolean roque, boolean enPassant) {

    public Movimento(int origem, int destino) {
        this(origem, destino, null, false, false);
    }

    @Override
    public String toString() {
        String texto = Tabuleiro.nomeCasa(origem) + Tabuleiro.nomeCasa(destino);
        if (promocao != null) {
            texto += Character.toLowerCase(promocao.letraFen());
        }
        return texto;
    }
}

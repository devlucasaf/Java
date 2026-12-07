package games.tabuleiro.xadrez;

public enum Situacao {
    EM_ANDAMENTO,
    XEQUE,
    XEQUE_MATE,
    AFOGAMENTO,
    EMPATE_50_LANCES,
    EMPATE_MATERIAL,
    EMPATE_REPETICAO;

    public boolean terminal() {
        return this != EM_ANDAMENTO && this != XEQUE;
    }
}

package application.estruturas.avl;

public class NoAVL {
    public int     chave;
    public NoAVL   esquerda;
    public NoAVL   direita;
    public int     altura;

    public NoAVL(int chave) {
        this.chave = chave;
        this.altura = 1;
    }
}

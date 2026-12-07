package games.arcade.tetris;

public class Peca {

    private final Tetromino tipo;
    private final int       rotacao;
    private final int       x;
    private final int       y;

    public Peca(Tetromino tipo, int rotacao, int x, int y) {
        this.tipo = tipo;
        this.rotacao = Math.floorMod(rotacao, 4);
        this.x = x;
        this.y = y;
    }

    public static Peca nova(Tetromino tipo) {
        return new Peca(tipo, 0, tipo.getColunaInicial(), tipo == Tetromino.I ? -1 : 0);
    }

    public Peca mover(int dx, int dy) {
        return new Peca(tipo, rotacao, x + dx, y + dy);
    }

    public Peca girar(boolean horario) {
        return new Peca(tipo, rotacao + (horario ? 1 : -1), x, y);
    }

    /** Células absolutas {coluna, linha} no tabuleiro. */
    public int[][] getCelulas() {
        int[][] relativas = tipo.getCelulas(rotacao);
        int[][] absolutas = new int[relativas.length][2];
        for (int i = 0; i < relativas.length; i++) {
            absolutas[i][0] = relativas[i][0] + x;
            absolutas[i][1] = relativas[i][1] + y;
        }
        return absolutas;
    }

    public Tetromino getTipo() {
        return tipo;
    }

    public int getRotacao() {
        return rotacao;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}

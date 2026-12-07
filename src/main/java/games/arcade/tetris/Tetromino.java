package games.arcade.tetris;

import java.awt.Color;

public enum Tetromino {

    I(new Color(0, 240, 240), new int[][] {
        {0, 0, 0, 0},
        {1, 1, 1, 1},
        {0, 0, 0, 0},
        {0, 0, 0, 0}
    }),
    J(new Color(30, 90, 255), new int[][] {
        {1, 0, 0},
        {1, 1, 1},
        {0, 0, 0}
    }),
    L(new Color(255, 160, 0), new int[][] {
        {0, 0, 1},
        {1, 1, 1},
        {0, 0, 0}
    }),
    O(new Color(240, 220, 0), new int[][] {
        {1, 1},
        {1, 1}
    }),
    S(new Color(0, 220, 80), new int[][] {
        {0, 1, 1},
        {1, 1, 0},
        {0, 0, 0}
    }),
    T(new Color(170, 0, 240), new int[][] {
        {0, 1, 0},
        {1, 1, 1},
        {0, 0, 0}
    }),
    Z(new Color(240, 40, 40), new int[][] {
        {1, 1, 0},
        {0, 1, 1},
        {0, 0, 0}
    });

    // --- TABELAS DE CHUTE SRS (y para baixo) ---
    // Índice: rotacaoOrigem * 2 + (horário ? 0 : 1)
    private static final int[][][] CHUTES_JLSTZ = {
        {{0, 0}, {-1, 0}, {-1, -1}, {0, 2}, {-1, 2}},
        {{0, 0}, {1, 0}, {1, -1}, {0, 2}, {1, 2}},
        {{0, 0}, {1, 0}, {1, 1}, {0, -2}, {1, -2}},
        {{0, 0}, {1, 0}, {1, 1}, {0, -2}, {1, -2}},
        {{0, 0}, {1, 0}, {1, -1}, {0, 2}, {1, 2}},
        {{0, 0}, {-1, 0}, {-1, -1}, {0, 2}, {-1, 2}},
        {{0, 0}, {-1, 0}, {-1, 1}, {0, -2}, {-1, -2}},
        {{0, 0}, {-1, 0}, {-1, 1}, {0, -2}, {-1, -2}}
    };

    private static final int[][][] CHUTES_I = {
        {{0, 0}, {-2, 0}, {1, 0}, {-2, 1}, {1, -2}},
        {{0, 0}, {-1, 0}, {2, 0}, {-1, -2}, {2, 1}},
        {{0, 0}, {-1, 0}, {2, 0}, {-1, -2}, {2, 1}},
        {{0, 0}, {2, 0}, {-1, 0}, {2, -1}, {-1, 2}},
        {{0, 0}, {2, 0}, {-1, 0}, {2, -1}, {-1, 2}},
        {{0, 0}, {1, 0}, {-2, 0}, {1, 2}, {-2, -1}},
        {{0, 0}, {1, 0}, {-2, 0}, {1, 2}, {-2, -1}},
        {{0, 0}, {-2, 0}, {1, 0}, {-2, 1}, {1, -2}}
    };

    private final Color     cor;
    private final int[][][] rotacoes;

    Tetromino(Color cor, int[][] formato) {
        this.cor = cor;
        this.rotacoes = new int[4][][];

        int[][] atual = formato;
        for (int r = 0; r < 4; r++) {
            rotacoes[r] = extrairCelulas(atual);
            atual = girarMatriz(atual);
        }
    }

    private static int[][] girarMatriz(int[][] m) {
        int n = m.length;
        int[][] girada = new int[n][n];
        for (int linha = 0; linha < n; linha++) {
            for (int coluna = 0; coluna < n; coluna++) {
                girada[coluna][n - 1 - linha] = m[linha][coluna];
            }
        }
        return girada;
    }

    private static int[][] extrairCelulas(int[][] m) {
        int[][] celulas = new int[4][];
        int i = 0;
        for (int linha = 0; linha < m.length; linha++) {
            for (int coluna = 0; coluna < m.length; coluna++) {
                if (m[linha][coluna] == 1) {
                    celulas[i++] = new int[] {coluna, linha};
                }
            }
        }
        return celulas;
    }

    public Color getCor() {
        return cor;
    }

    /** Células relativas {coluna, linha} para a rotação informada (0 a 3). */
    public int[][] getCelulas(int rotacao) {
        return rotacoes[Math.floorMod(rotacao, 4)];
    }

    public int[][] getChutes(int rotacaoOrigem, boolean horario) {
        if (this == O) {
            return new int[][] {{0, 0}};
        }

        int indice = Math.floorMod(rotacaoOrigem, 4) * 2 + (horario ? 0 : 1);
        return this == I ? CHUTES_I[indice] : CHUTES_JLSTZ[indice];
    }

    public int getColunaInicial() {
        return this == O ? 4 : 3;
    }
}

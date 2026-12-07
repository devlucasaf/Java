package application.simuladores.automatocelular;

import java.util.Random;

public class Grade {

    private final int       linhas;
    private final int       colunas;
    private boolean[][]     celulas;
    private boolean[][]     buffer;
    private long            geracao;

    public Grade(int linhas, int colunas) {
        if (linhas < 3 || colunas < 3) {
            throw new IllegalArgumentException("A grade deve ter pelo menos 3x3 células");
        }

        this.linhas = linhas;
        this.colunas = colunas;
        this.celulas = new boolean[linhas][colunas];
        this.buffer = new boolean[linhas][colunas];
    }

    public int getLinhas() {
        return linhas;
    }

    public int getColunas() {
        return colunas;
    }

    public long getGeracao() {
        return geracao;
    }

    public boolean isViva(int linha, int coluna) {
        return celulas[normalizar(linha, linhas)][normalizar(coluna, colunas)];
    }

    public void definir(int linha, int coluna, boolean viva) {
        celulas[normalizar(linha, linhas)][normalizar(coluna, colunas)] = viva;
    }

    public void alternar(int linha, int coluna) {
        definir(linha, coluna, !isViva(linha, coluna));
    }

    public int contarVivas() {
        int total = 0;
        for (boolean[] linha : celulas) {
            for (boolean viva : linha) {
                if (viva) {
                    total++;
                }
            }
        }
        return total;
    }

    public int contarVizinhos(int linha, int coluna) {
        int total = 0;
        for (int dl = -1; dl <= 1; dl++) {
            for (int dc = -1; dc <= 1; dc++) {
                if ((dl != 0 || dc != 0) && isViva(linha + dl, coluna + dc)) {
                    total++;
                }
            }
        }
        return total;
    }

    // --- CALCULA A PRÓXIMA GERAÇÃO USANDO DUPLO BUFFER ---
    public void avancar(Regra regra) {
        for (int l = 0; l < linhas; l++) {
            for (int c = 0; c < colunas; c++) {
                buffer[l][c] = regra.proximoEstado(celulas[l][c], contarVizinhos(l, c));
            }
        }

        boolean[][] anterior = celulas;
        celulas = buffer;
        buffer = anterior;
        geracao++;
    }

    public void limpar() {
        for (boolean[] linha : celulas) {
            java.util.Arrays.fill(linha, false);
        }
        geracao = 0;
    }

    public void aleatorizar(Random random, double densidade) {
        for (int l = 0; l < linhas; l++) {
            for (int c = 0; c < colunas; c++) {
                celulas[l][c] = random.nextDouble() < densidade;
            }
        }
        geracao = 0;
    }

    // --- LIMPA A GRADE E POSICIONA O PADRÃO CENTRALIZADO ---
    public void carregar(Padrao padrao) {
        limpar();
        int linhaInicial = (linhas - padrao.altura()) / 2;
        int colunaInicial = (colunas - padrao.largura()) / 2;
        inserir(padrao, linhaInicial, colunaInicial);
    }

    public void inserir(Padrao padrao, int linhaInicial, int colunaInicial) {
        String[] desenho = padrao.getDesenho();
        for (int l = 0; l < desenho.length; l++) {
            for (int c = 0; c < desenho[l].length(); c++) {
                if (desenho[l].charAt(c) == 'O') {
                    definir(linhaInicial + l, colunaInicial + c, true);
                }
            }
        }
    }

    private static int normalizar(int valor, int limite) {
        return Math.floorMod(valor, limite);
    }
}

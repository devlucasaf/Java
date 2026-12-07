package games.arcade.tetris;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public class Tabuleiro {

    public static final int         COLUNAS = 10;
    public static final int         LINHAS = 20;
    public static final int         TAMANHO_FILA = 3;

    private static final int[]      PONTOS_POR_LINHAS = {0, 100, 300, 500, 800};
    private static final long       ATRASO_TRAVAMENTO = 500;
    private static final int        LIMITE_REINICIOS_TRAVAMENTO = 15;

    private final Tetromino[][]     grade = new Tetromino[LINHAS][COLUNAS];
    private final Deque<Tetromino>  fila = new ArrayDeque<>();
    private final SacolaAleatoria   sacola;

    private Peca                    pecaAtual;
    private Tetromino               pecaSegurada;
    private boolean                 podeSegurar;

    private int                     pontos;
    private int                     linhas;
    private int                     nivel;
    private boolean                 fimDeJogo;

    private long                    acumuladorGravidade;
    private long                    tempoNoChao;
    private int                     reiniciosTravamento;

    public Tabuleiro() {
        this(new Random());
    }

    public Tabuleiro(Random aleatorio) {
        this.sacola = new SacolaAleatoria(aleatorio);
        reiniciar();
    }

    public void reiniciar() {
        for (Tetromino[] linha : grade) {
            Arrays.fill(linha, null);
        }
        fila.clear();
        pecaSegurada = null;
        pontos = 0;
        linhas = 0;
        nivel = 1;
        fimDeJogo = false;
        completarFila();
        gerarProximaPeca();
    }

    // --- GERAÇÃO DE PEÇAS ---

    private void completarFila() {
        while (fila.size() < TAMANHO_FILA) {
            fila.addLast(sacola.proxima());
        }
    }

    private void gerarProximaPeca() {
        Tetromino tipo = fila.removeFirst();
        completarFila();
        iniciarPeca(tipo);
        podeSegurar = true;
    }

    private void iniciarPeca(Tetromino tipo) {
        pecaAtual = Peca.nova(tipo);
        acumuladorGravidade = 0;
        tempoNoChao = 0;
        reiniciosTravamento = 0;

        if (!posicaoValida(pecaAtual)) {
            fimDeJogo = true;
        }
    }

    // --- COLISÃO ---

    public boolean posicaoValida(Peca peca) {
        for (int[] celula : peca.getCelulas()) {
            int coluna = celula[0];
            int linha = celula[1];
            if (coluna < 0 || coluna >= COLUNAS || linha >= LINHAS) {
                return false;
            }

            if (linha >= 0 && grade[linha][coluna] != null) {
                return false;
            }
        }
        return true;
    }

    private boolean estaNoChao() {
        return !posicaoValida(pecaAtual.mover(0, 1));
    }

    // --- AÇÕES DO JOGADOR ---

    public boolean moverEsquerda() {
        return tentarMover(-1);
    }

    public boolean moverDireita() {
        return tentarMover(1);
    }

    private boolean tentarMover(int dx) {
        if (fimDeJogo) {
            return false;
        }

        Peca movida = pecaAtual.mover(dx, 0);
        if (!posicaoValida(movida)) {
            return false;
        }

        pecaAtual = movida;
        reiniciarTravamento();
        return true;
    }

    public boolean girar(boolean horario) {
        if (fimDeJogo) {
            return false;
        }

        Peca girada = pecaAtual.girar(horario);
        for (int[] chute : pecaAtual.getTipo().getChutes(pecaAtual.getRotacao(), horario)) {
            Peca tentativa = girada.mover(chute[0], chute[1]);
            if (posicaoValida(tentativa)) {
                pecaAtual = tentativa;
                reiniciarTravamento();
                return true;
            }
        }
        return false;
    }

    public boolean descerSuave() {
        if (fimDeJogo) {
            return false;
        }

        Peca descida = pecaAtual.mover(0, 1);
        if (!posicaoValida(descida)) {
            return false;
        }

        pecaAtual = descida;
        pontos += 1;
        acumuladorGravidade = 0;
        return true;
    }

    public int quedaRapida() {
        if (fimDeJogo) {
            return 0;
        }

        int distancia = 0;
        while (posicaoValida(pecaAtual.mover(0, 1))) {
            pecaAtual = pecaAtual.mover(0, 1);
            distancia++;
        }
        pontos += distancia * 2;
        fixarPeca();
        return distancia;
    }

    public boolean segurar() {
        if (fimDeJogo || !podeSegurar) {
            return false;
        }

        Tetromino atual = pecaAtual.getTipo();
        if (pecaSegurada == null) {
            pecaSegurada = atual;
            gerarProximaPeca();
        } else {
            Tetromino trocada = pecaSegurada;
            pecaSegurada = atual;
            iniciarPeca(trocada);
        }
        podeSegurar = false;
        return true;
    }

    private void reiniciarTravamento() {
        if (reiniciosTravamento < LIMITE_REINICIOS_TRAVAMENTO) {
            tempoNoChao = 0;
            reiniciosTravamento++;
        }
    }

    // --- GRAVIDADE E TRAVAMENTO ---

    public void atualizar(long milissegundos) {
        if (fimDeJogo) {
            return;
        }

        if (estaNoChao()) {
            acumuladorGravidade = 0;
            tempoNoChao += milissegundos;
            if (tempoNoChao >= ATRASO_TRAVAMENTO) {
                fixarPeca();
            }
            return;
        }

        tempoNoChao = 0;
        acumuladorGravidade += milissegundos;
        long intervalo = getIntervaloGravidade();
        while (acumuladorGravidade >= intervalo && !estaNoChao()) {
            pecaAtual = pecaAtual.mover(0, 1);
            acumuladorGravidade -= intervalo;
        }
    }

    public long getIntervaloGravidade() {
        double segundos = Math.pow(0.8 - (nivel - 1) * 0.007, nivel - 1);
        return Math.max(20, Math.round(segundos * 1000));
    }

    private void fixarPeca() {
        boolean acimaDoTopo = false;
        for (int[] celula : pecaAtual.getCelulas()) {
            if (celula[1] < 0) {
                acimaDoTopo = true;
                continue;
            }
            grade[celula[1]][celula[0]] = pecaAtual.getTipo();
        }

        int limpas = limparLinhas();
        if (limpas > 0) {
            pontos += PONTOS_POR_LINHAS[limpas] * nivel;
            linhas += limpas;
            nivel = 1 + linhas / 10;
        }

        if (acimaDoTopo && limpas == 0) {
            fimDeJogo = true;
            return;
        }

        gerarProximaPeca();
    }

    private int limparLinhas() {
        int limpas = 0;
        for (int linha = LINHAS - 1; linha >= 0; linha--) {
            if (linhaCompleta(linha)) {
                removerLinha(linha);
                limpas++;
                linha++;
            }
        }
        return limpas;
    }

    private boolean linhaCompleta(int linha) {
        for (int coluna = 0; coluna < COLUNAS; coluna++) {
            if (grade[linha][coluna] == null) {
                return false;
            }
        }
        return true;
    }

    private void removerLinha(int linhaRemovida) {
        for (int linha = linhaRemovida; linha > 0; linha--) {
            grade[linha] = grade[linha - 1];
        }
        grade[0] = new Tetromino[COLUNAS];
    }

    // --- CONSULTAS ---

    public Peca getPecaFantasma() {
        Peca fantasma = pecaAtual;
        while (posicaoValida(fantasma.mover(0, 1))) {
            fantasma = fantasma.mover(0, 1);
        }
        return fantasma;
    }

    public List<Tetromino> getFila() {
        return new ArrayList<>(fila);
    }

    public Tetromino getCelula(int linha, int coluna) {
        return grade[linha][coluna];
    }

    public Peca getPecaAtual() {
        return pecaAtual;
    }

    public Tetromino getPecaSegurada() {
        return pecaSegurada;
    }

    public boolean podeSegurar() {
        return podeSegurar;
    }

    public int getPontos() {
        return pontos;
    }

    public int getLinhas() {
        return linhas;
    }

    public int getNivel() {
        return nivel;
    }

    public boolean isFimDeJogo() {
        return fimDeJogo;
    }

    // --- MANIPULAÇÃO DIRETA (útil para testes e cenários) ---

    public void preencherCelula(int linha, int coluna, Tetromino tipo) {
        grade[linha][coluna] = tipo;
    }

    public void definirPecaAtual(Peca peca) {
        pecaAtual = peca;
        tempoNoChao = 0;
        acumuladorGravidade = 0;
    }
}

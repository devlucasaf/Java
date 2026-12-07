package games.tabuleiro.xadrez;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public class Tabuleiro {

    public static final String FEN_INICIAL = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private static final int ROQUE_REI_BRANCAS  = 1;
    private static final int ROQUE_DAMA_BRANCAS = 2;
    private static final int ROQUE_REI_PRETAS   = 4;
    private static final int ROQUE_DAMA_PRETAS  = 8;

    private static final int[][] SALTOS_CAVALO = {{1, 2}, {2, 1}, {2, -1}, {1, -2}, {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}};
    private static final int[][] PASSOS_REI    = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};
    private static final int[][] DIAGONAIS     = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
    private static final int[][] RETAS         = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private static final TipoPeca[] PROMOCOES = {TipoPeca.DAMA, TipoPeca.TORRE, TipoPeca.BISPO, TipoPeca.CAVALO};

    private static final int[]    MASCARA_ROQUE      = new int[64];
    private static final long[][] ZOBRIST_PECAS      = new long[12][64];
    private static final long[]   ZOBRIST_ROQUES     = new long[16];
    private static final long[]   ZOBRIST_EN_PASSANT = new long[64];
    private static final long     ZOBRIST_VEZ;

    static {
        Arrays.fill(MASCARA_ROQUE, 15);
        MASCARA_ROQUE[0] = 15 & ~ROQUE_DAMA_BRANCAS;
        MASCARA_ROQUE[7] = 15 & ~ROQUE_REI_BRANCAS;
        MASCARA_ROQUE[4] = 15 & ~(ROQUE_REI_BRANCAS | ROQUE_DAMA_BRANCAS);
        MASCARA_ROQUE[56] = 15 & ~ROQUE_DAMA_PRETAS;
        MASCARA_ROQUE[63] = 15 & ~ROQUE_REI_PRETAS;
        MASCARA_ROQUE[60] = 15 & ~(ROQUE_REI_PRETAS | ROQUE_DAMA_PRETAS);

        Random r = new Random(2026);
        for (long[] linha : ZOBRIST_PECAS) {
            for (int i = 0; i < 64; i++) {
                linha[i] = r.nextLong();
            }
        }
        for (int i = 0; i < 16; i++) {
            ZOBRIST_ROQUES[i] = r.nextLong();
        }
        for (int i = 0; i < 64; i++) {
            ZOBRIST_EN_PASSANT[i] = r.nextLong();
        }
        ZOBRIST_VEZ = r.nextLong();
    }

    private record Registro(Movimento movimento, Peca movida, Peca capturada, int roques, int enPassant,
                            int meioLances, long hash) {
    }

    private final Peca[] casas = new Peca[64];
    private final int[] reis = new int[2];
    private final Deque<Registro> historico = new ArrayDeque<>();
    private Cor  vez = Cor.BRANCAS;
    private int  roques;
    private int  enPassant = -1;
    private int  meioLances;
    private int  numeroLance = 1;
    private long hash;

    public Tabuleiro() {
        carregarFen(FEN_INICIAL);
    }

    private Tabuleiro(boolean vazio) {
    }

    public static Tabuleiro deFen(String fen) {
        Tabuleiro t = new Tabuleiro(true);
        t.carregarFen(fen);
        return t;
    }

    public Tabuleiro copia() {
        Tabuleiro t = new Tabuleiro(true);
        System.arraycopy(casas, 0, t.casas, 0, 64);

        t.reis[0] = reis[0];
        t.reis[1] = reis[1];
        t.historico.addAll(historico);
        t.vez = vez;
        t.roques = roques;
        t.enPassant = enPassant;
        t.meioLances = meioLances;
        t.numeroLance = numeroLance;
        t.hash = hash;

        return t;
    }

    // --- FEN ---
    private void carregarFen(String fen) {
        String[] partes = fen.trim().split("\\s+");
        String[] linhas = partes[0].split("/");
        if (linhas.length != 8) {
            throw new IllegalArgumentException("FEN inválida: " + fen);
        }

        Arrays.fill(casas, null);
        for (int i = 0; i < 8; i++) {
            int linha = 7 - i;
            int coluna = 0;
            for (char ch : linhas[i].toCharArray()) {
                if (Character.isDigit(ch)) {
                    coluna += ch - '0';
                } else {
                    casas[linha * 8 + coluna] = Peca.deFen(ch);
                    coluna++;
                }
            }
        }

        vez = partes.length > 1 && partes[1].equals("b") ? Cor.PRETAS : Cor.BRANCAS;
        roques = 0;
        if (partes.length > 2) {
            for (char ch : partes[2].toCharArray()) {
                switch (ch) {
                    case 'K' -> roques |= ROQUE_REI_BRANCAS;
                    case 'Q' -> roques |= ROQUE_DAMA_BRANCAS;
                    case 'k' -> roques |= ROQUE_REI_PRETAS;
                    case 'q' -> roques |= ROQUE_DAMA_PRETAS;
                    default -> { }
                }
            }
        }
        enPassant = partes.length > 3 && !partes[3].equals("-") ? casa(partes[3]) : -1;
        meioLances = partes.length > 4 ? Integer.parseInt(partes[4]) : 0;
        numeroLance = partes.length > 5 ? Integer.parseInt(partes[5]) : 1;

        for (int i = 0; i < 64; i++) {
            if (casas[i] != null && casas[i].tipo() == TipoPeca.REI) {
                reis[casas[i].cor().ordinal()] = i;
            }
        }
        historico.clear();
        hash = calcularHash();
    }

    public String paraFen() {
        StringBuilder sb = new StringBuilder();
        for (int linha = 7; linha >= 0; linha--) {
            int vazias = 0;
            for (int coluna = 0; coluna < 8; coluna++) {
                Peca p = casas[linha * 8 + coluna];
                if (p == null) {
                    vazias++;
                    continue;
                }

                if (vazias > 0) {
                    sb.append(vazias);
                    vazias = 0;
                }
                sb.append(p.letraFen());
            }

            if (vazias > 0) {
                sb.append(vazias);
            }

            if (linha > 0) {
                sb.append('/');
            }
        }

        sb.append(vez == Cor.BRANCAS ? " w " : " b ");
        String r = ((roques & ROQUE_REI_BRANCAS) != 0 ? "K" : "") + ((roques & ROQUE_DAMA_BRANCAS) != 0 ? "Q" : "")
                + ((roques & ROQUE_REI_PRETAS) != 0 ? "k" : "") + ((roques & ROQUE_DAMA_PRETAS) != 0 ? "q" : "");
        sb.append(r.isEmpty() ? "-" : r).append(' ');
        sb.append(enPassant >= 0 ? nomeCasa(enPassant) : "-").append(' ');
        sb.append(meioLances).append(' ').append(numeroLance);
        return sb.toString();
    }

    public static String nomeCasa(int casa) {
        return "" + (char) ('a' + casa % 8) + (char) ('1' + casa / 8);
    }

    public static int casa(String nome) {
        return (nome.charAt(1) - '1') * 8 + (nome.charAt(0) - 'a');
    }

    // --- ACESSO ---
    public Peca peca(int casa) {
        return casas[casa];
    }

    public Cor getVez() {
        return vez;
    }

    public int getMeioLances() {
        return meioLances;
    }

    public int tamanhoHistorico() {
        return historico.size();
    }

    public Movimento ultimoMovimento() {
        return historico.isEmpty() ? null : historico.peek().movimento();
    }

    public int casaDoRei(Cor cor) {
        return reis[cor.ordinal()];
    }

    public boolean emXeque() {
        return atacada(reis[vez.ordinal()], vez.oposta());
    }

    // --- FAZER / DESFAZER ---
    public void fazer(Movimento m) {
        Peca movida = casas[m.origem()];
        int casaCaptura = m.enPassant() ? m.destino() + (vez == Cor.BRANCAS ? -8 : 8) : m.destino();
        Peca capturada = casas[casaCaptura];
        historico.push(new Registro(m, movida, capturada, roques, enPassant, meioLances, hash));

        casas[casaCaptura] = null;
        casas[m.destino()] = m.promocao() != null ? Peca.de(m.promocao(), vez) : movida;
        casas[m.origem()] = null;

        if (m.roque()) {
            int base = m.origem() - m.origem() % 8;
            boolean ladoRei = m.destino() % 8 == 6;
            int torreDe = base + (ladoRei ? 7 : 0);
            int torrePara = base + (ladoRei ? 5 : 3);
            casas[torrePara] = casas[torreDe];
            casas[torreDe] = null;
        }

        if (movida.tipo() == TipoPeca.REI) {
            reis[vez.ordinal()] = m.destino();
        }

        enPassant = -1;
        if (movida.tipo() == TipoPeca.PEAO && Math.abs(m.destino() - m.origem()) == 16) {
            enPassant = (m.origem() + m.destino()) / 2;
        }

        meioLances = movida.tipo() == TipoPeca.PEAO || capturada != null ? 0 : meioLances + 1;
        roques &= MASCARA_ROQUE[m.origem()] & MASCARA_ROQUE[m.destino()];
        if (vez == Cor.PRETAS) {
            numeroLance++;
        }
        vez = vez.oposta();
        hash = calcularHash();
    }

    public void desfazer() {
        Registro r = historico.pop();
        Movimento m = r.movimento();
        vez = vez.oposta();
        if (vez == Cor.PRETAS) {
            numeroLance--;
        }

        casas[m.origem()] = r.movida();
        casas[m.destino()] = null;
        int casaCaptura = m.enPassant() ? m.destino() + (vez == Cor.BRANCAS ? -8 : 8) : m.destino();
        casas[casaCaptura] = r.capturada();

        if (m.roque()) {
            int base = m.origem() - m.origem() % 8;
            boolean ladoRei = m.destino() % 8 == 6;
            int torreDe = base + (ladoRei ? 7 : 0);
            int torrePara = base + (ladoRei ? 5 : 3);
            casas[torreDe] = casas[torrePara];
            casas[torrePara] = null;
        }

        if (r.movida().tipo() == TipoPeca.REI) {
            reis[vez.ordinal()] = m.origem();
        }

        roques = r.roques();
        enPassant = r.enPassant();
        meioLances = r.meioLances();
        hash = r.hash();
    }

    private long calcularHash() {
        long h = 0;
        for (int i = 0; i < 64; i++) {
            if (casas[i] != null) {
                h ^= ZOBRIST_PECAS[casas[i].indice()][i];
            }
        }
        h ^= ZOBRIST_ROQUES[roques];
        if (enPassant >= 0) {
            h ^= ZOBRIST_EN_PASSANT[enPassant];
        }
        if (vez == Cor.PRETAS) {
            h ^= ZOBRIST_VEZ;
        }
        return h;
    }

    // --- GERAÇÃO DE MOVIMENTOS ---
    public List<Movimento> movimentosLegais() {
        return filtrarLegais(movimentosPseudoLegais(), false);
    }

    public List<Movimento> capturasLegais() {
        return filtrarLegais(movimentosPseudoLegais(), true);
    }

    public boolean ehCaptura(Movimento m) {
        return m.enPassant() || casas[m.destino()] != null;
    }

    private List<Movimento> filtrarLegais(List<Movimento> pseudo, boolean apenasCapturas) {
        List<Movimento> legais = new ArrayList<>(pseudo.size());
        Cor cor = vez;
        for (Movimento m : pseudo) {
            if (apenasCapturas && !ehCaptura(m) && m.promocao() == null) {
                continue;
            }

            fazer(m);
            if (!atacada(reis[cor.ordinal()], vez)) {
                legais.add(m);
            }
            desfazer();
        }
        return legais;
    }

    private List<Movimento> movimentosPseudoLegais() {
        List<Movimento> lista = new ArrayList<>(48);
        for (int casa = 0; casa < 64; casa++) {
            Peca p = casas[casa];
            if (p == null || p.cor() != vez) {
                continue;
            }

            switch (p.tipo()) {
                case PEAO -> gerarPeao(casa, lista);
                case CAVALO -> gerarSaltos(casa, SALTOS_CAVALO, lista);
                case BISPO -> gerarDeslizes(casa, DIAGONAIS, lista);
                case TORRE -> gerarDeslizes(casa, RETAS, lista);
                case DAMA -> {
                    gerarDeslizes(casa, DIAGONAIS, lista);
                    gerarDeslizes(casa, RETAS, lista);
                }
                case REI -> {
                    gerarSaltos(casa, PASSOS_REI, lista);
                    gerarRoques(lista);
                }
            }
        }
        return lista;
    }

    private void gerarSaltos(int casa, int[][] direcoes, List<Movimento> lista) {
        int linha = casa / 8;
        int coluna = casa % 8;
        for (int[] d : direcoes) {
            int nl = linha + d[0];
            int nc = coluna + d[1];
            if (!dentro(nl, nc)) {
                continue;
            }

            Peca alvo = casas[nl * 8 + nc];
            if (alvo == null || alvo.cor() != vez) {
                lista.add(new Movimento(casa, nl * 8 + nc));
            }
        }
    }

    private void gerarDeslizes(int casa, int[][] direcoes, List<Movimento> lista) {
        int linha = casa / 8;
        int coluna = casa % 8;
        for (int[] d : direcoes) {
            int nl = linha + d[0];
            int nc = coluna + d[1];
            while (dentro(nl, nc)) {
                Peca alvo = casas[nl * 8 + nc];
                if (alvo == null) {
                    lista.add(new Movimento(casa, nl * 8 + nc));
                } else {
                    if (alvo.cor() != vez) {
                        lista.add(new Movimento(casa, nl * 8 + nc));
                    }
                    break;
                }
                nl += d[0];
                nc += d[1];
            }
        }
    }

    private void gerarPeao(int casa, List<Movimento> lista) {
        int direcao = vez == Cor.BRANCAS ? 1 : -1;
        int linhaInicial = vez == Cor.BRANCAS ? 1 : 6;
        int linha = casa / 8;
        int coluna = casa % 8;
        int nl = linha + direcao;
        if (nl < 0 || nl > 7) {
            return;
        }

        int frente = nl * 8 + coluna;
        if (casas[frente] == null) {
            adicionarPeao(casa, frente, lista);
            int duplo = frente + 8 * direcao;
            if (linha == linhaInicial && casas[duplo] == null) {
                lista.add(new Movimento(casa, duplo));
            }
        }

        for (int dc = -1; dc <= 1; dc += 2) {
            int nc = coluna + dc;
            if (nc < 0 || nc > 7) {
                continue;
            }

            int destino = nl * 8 + nc;
            Peca alvo = casas[destino];
            if (alvo != null && alvo.cor() != vez) {
                adicionarPeao(casa, destino, lista);
            } else if (alvo == null && destino == enPassant) {
                lista.add(new Movimento(casa, destino, null, false, true));
            }
        }
    }

    private void adicionarPeao(int origem, int destino, List<Movimento> lista) {
        int linhaDestino = destino / 8;
        if (linhaDestino == 0 || linhaDestino == 7) {
            for (TipoPeca t : PROMOCOES) {
                lista.add(new Movimento(origem, destino, t, false, false));
            }
            return;
        }
        lista.add(new Movimento(origem, destino));
    }

    private void gerarRoques(List<Movimento> lista) {
        int base = vez == Cor.BRANCAS ? 0 : 56;
        int bitRei = vez == Cor.BRANCAS ? ROQUE_REI_BRANCAS : ROQUE_REI_PRETAS;
        int bitDama = vez == Cor.BRANCAS ? ROQUE_DAMA_BRANCAS : ROQUE_DAMA_PRETAS;
        Cor inimigo = vez.oposta();
        Peca torre = Peca.de(TipoPeca.TORRE, vez);
        if (reis[vez.ordinal()] != base + 4) {
            return;
        }

        if ((roques & bitRei) != 0 && torre.equals(casas[base + 7]) && casas[base + 5] == null && casas[base + 6] == null
                && !atacada(base + 4, inimigo) && !atacada(base + 5, inimigo) && !atacada(base + 6, inimigo)) {
            lista.add(new Movimento(base + 4, base + 6, null, true, false));
        }

        if ((roques & bitDama) != 0 && torre.equals(casas[base]) && casas[base + 1] == null && casas[base + 2] == null
                && casas[base + 3] == null && !atacada(base + 4, inimigo) && !atacada(base + 3, inimigo)
                && !atacada(base + 2, inimigo)) {
            lista.add(new Movimento(base + 4, base + 2, null, true, false));
        }
    }

    private static boolean dentro(int linha, int coluna) {
        return linha >= 0 && linha < 8 && coluna >= 0 && coluna < 8;
    }

    // --- ATAQUES ---
    public boolean atacada(int casa, Cor atacante) {
        int linha = casa / 8;
        int coluna = casa % 8;

        int linhaPeao = linha - (atacante == Cor.BRANCAS ? 1 : -1);
        if (linhaPeao >= 0 && linhaPeao < 8) {
            for (int dc = -1; dc <= 1; dc += 2) {
                int nc = coluna + dc;
                if (nc >= 0 && nc < 8 && ehPeca(linhaPeao * 8 + nc, TipoPeca.PEAO, atacante)) {
                    return true;
                }
            }
        }

        if (atacadaPorSalto(linha, coluna, SALTOS_CAVALO, TipoPeca.CAVALO, atacante)
                || atacadaPorSalto(linha, coluna, PASSOS_REI, TipoPeca.REI, atacante)) {
            return true;
        }

        return atacadaPorDeslize(linha, coluna, RETAS, TipoPeca.TORRE, atacante)
                || atacadaPorDeslize(linha, coluna, DIAGONAIS, TipoPeca.BISPO, atacante);
    }

    private boolean atacadaPorSalto(int linha, int coluna, int[][] direcoes, TipoPeca tipo, Cor atacante) {
        for (int[] d : direcoes) {
            int nl = linha + d[0];
            int nc = coluna + d[1];
            if (dentro(nl, nc) && ehPeca(nl * 8 + nc, tipo, atacante)) {
                return true;
            }
        }
        return false;
    }

    private boolean atacadaPorDeslize(int linha, int coluna, int[][] direcoes, TipoPeca tipo, Cor atacante) {
        for (int[] d : direcoes) {
            int nl = linha + d[0];
            int nc = coluna + d[1];
            while (dentro(nl, nc)) {
                Peca p = casas[nl * 8 + nc];
                if (p != null) {
                    if (p.cor() == atacante && (p.tipo() == tipo || p.tipo() == TipoPeca.DAMA)) {
                        return true;
                    }
                    break;
                }
                nl += d[0];
                nc += d[1];
            }
        }
        return false;
    }

    private boolean ehPeca(int casa, TipoPeca tipo, Cor cor) {
        Peca p = casas[casa];
        return p != null && p.tipo() == tipo && p.cor() == cor;
    }

    // --- FIM DE JOGO ---
    public Situacao situacao() {
        if (movimentosLegais().isEmpty()) {
            return emXeque() ? Situacao.XEQUE_MATE : Situacao.AFOGAMENTO;
        }

        if (meioLances >= 100) {
            return Situacao.EMPATE_50_LANCES;
        }

        if (materialInsuficiente()) {
            return Situacao.EMPATE_MATERIAL;
        }

        if (repeticoes() >= 2) {
            return Situacao.EMPATE_REPETICAO;
        }
        return emXeque() ? Situacao.XEQUE : Situacao.EM_ANDAMENTO;
    }

    public int repeticoes() {
        int vezes = 0;
        int i = 0;
        for (Registro r : historico) {
            if (i++ >= meioLances) {
                break;
            }

            if (r.hash() == hash) {
                vezes++;
            }
        }
        return vezes;
    }

    public boolean materialInsuficiente() {
        int cavalos = 0;
        int bisposClaros = 0;
        int bisposEscuros = 0;
        for (int i = 0; i < 64; i++) {
            Peca p = casas[i];
            if (p == null || p.tipo() == TipoPeca.REI) {
                continue;
            }

            switch (p.tipo()) {
                case CAVALO -> cavalos++;
                case BISPO -> {
                    if ((i / 8 + i % 8) % 2 == 0) {
                        bisposEscuros++;
                    } else {
                        bisposClaros++;
                    }
                }
                default -> {
                    return false;
                }
            }
        }

        int menores = cavalos + bisposClaros + bisposEscuros;
        if (menores <= 1) {
            return true;
        }
        return cavalos == 0 && (bisposClaros == 0 || bisposEscuros == 0);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int linha = 7; linha >= 0; linha--) {
            sb.append(linha + 1).append(' ');
            for (int coluna = 0; coluna < 8; coluna++) {
                Peca p = casas[linha * 8 + coluna];
                sb.append(p == null ? '.' : p.letraFen()).append(' ');
            }
            sb.append('\n');
        }
        sb.append("  a b c d e f g h\n");
        return sb.toString();
    }
}

package games.tabuleiro.xadrez;

import java.util.Comparator;
import java.util.List;

public class IA {

    private static final int MATE = 1_000_000;
    private static final int INFINITO = 10_000_000;

    // --- TABELAS DE POSIÇÃO (vista das brancas, linha 8 no topo) ---
    private static final int[] TABELA_PEAO = {
            0, 0, 0, 0, 0, 0, 0, 0,
            50, 50, 50, 50, 50, 50, 50, 50,
            10, 10, 20, 30, 30, 20, 10, 10,
            5, 5, 10, 25, 25, 10, 5, 5,
            0, 0, 0, 20, 20, 0, 0, 0,
            5, -5, -10, 0, 0, -10, -5, 5,
            5, 10, 10, -20, -20, 10, 10, 5,
            0, 0, 0, 0, 0, 0, 0, 0
    };

    private static final int[] TABELA_CAVALO = {
            -50, -40, -30, -30, -30, -30, -40, -50,
            -40, -20, 0, 0, 0, 0, -20, -40,
            -30, 0, 10, 15, 15, 10, 0, -30,
            -30, 5, 15, 20, 20, 15, 5, -30,
            -30, 0, 15, 20, 20, 15, 0, -30,
            -30, 5, 10, 15, 15, 10, 5, -30,
            -40, -20, 0, 5, 5, 0, -20, -40,
            -50, -40, -30, -30, -30, -30, -40, -50
    };

    private static final int[] TABELA_BISPO = {
            -20, -10, -10, -10, -10, -10, -10, -20,
            -10, 0, 0, 0, 0, 0, 0, -10,
            -10, 0, 5, 10, 10, 5, 0, -10,
            -10, 5, 5, 10, 10, 5, 5, -10,
            -10, 0, 10, 10, 10, 10, 0, -10,
            -10, 10, 10, 10, 10, 10, 10, -10,
            -10, 5, 0, 0, 0, 0, 5, -10,
            -20, -10, -10, -10, -10, -10, -10, -20
    };

    private static final int[] TABELA_TORRE = {
            0, 0, 0, 0, 0, 0, 0, 0,
            5, 10, 10, 10, 10, 10, 10, 5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            0, 0, 0, 5, 5, 0, 0, 0
    };

    private static final int[] TABELA_DAMA = {
            -20, -10, -10, -5, -5, -10, -10, -20,
            -10, 0, 0, 0, 0, 0, 0, -10,
            -10, 0, 5, 5, 5, 5, 0, -10,
            -5, 0, 5, 5, 5, 5, 0, -5,
            0, 0, 5, 5, 5, 5, 0, -5,
            -10, 5, 5, 5, 5, 5, 0, -10,
            -10, 0, 5, 0, 0, 0, 0, -10,
            -20, -10, -10, -5, -5, -10, -10, -20
    };

    private static final int[] TABELA_REI_MEIO = {
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -20, -30, -30, -40, -40, -30, -30, -20,
            -10, -20, -20, -20, -20, -20, -20, -10,
            20, 20, 0, 0, 0, 0, 20, 20,
            20, 30, 10, 0, 0, 10, 30, 20
    };

    private static final int[] TABELA_REI_FINAL = {
            -50, -40, -30, -20, -20, -30, -40, -50,
            -30, -20, -10, 0, 0, -10, -20, -30,
            -30, -10, 20, 30, 30, 20, -10, -30,
            -30, -10, 30, 40, 40, 30, -10, -30,
            -30, -10, 30, 40, 40, 30, -10, -30,
            -30, -10, 20, 30, 30, 20, -10, -30,
            -30, -30, 0, 0, 0, 0, -30, -30,
            -50, -30, -30, -30, -30, -30, -30, -50
    };

    private static final int[][] TABELAS = {
            TABELA_PEAO, TABELA_CAVALO, TABELA_BISPO,
            TABELA_TORRE, TABELA_DAMA, TABELA_REI_MEIO
    };

    private long    prazo;
    private long    nos;
    private boolean abortado;
    private int     profundidadeAlcancada;

    public Movimento melhorMovimento(Tabuleiro tabuleiro, long limiteMs) {
        prazo = System.currentTimeMillis() + limiteMs;
        nos = 0;
        abortado = false;
        profundidadeAlcancada = 0;

        List<Movimento> raiz = tabuleiro.movimentosLegais();
        if (raiz.isEmpty()) {
            return null;
        }

        ordenar(tabuleiro, raiz);
        Movimento melhor = raiz.get(0);
        if (raiz.size() == 1) {
            return melhor;
        }

        for (int profundidade = 1; profundidade <= 64; profundidade++) {
            raiz.remove(melhor);
            raiz.add(0, melhor);

            int alfa = -INFINITO;
            Movimento melhorIteracao = null;
            for (Movimento m : raiz) {
                tabuleiro.fazer(m);
                int valor = -negamax(tabuleiro, profundidade - 1, -INFINITO, -alfa, 1);
                tabuleiro.desfazer();
                if (abortado) {
                    break;
                }

                if (valor > alfa) {
                    alfa = valor;
                    melhorIteracao = m;
                }
            }

            if (melhorIteracao != null) {
                melhor = melhorIteracao;
            }

            if (abortado) {
                break;
            }

            profundidadeAlcancada = profundidade;
            if (Math.abs(alfa) > MATE - 1000) {
                break;
            }
        }
        return melhor;
    }

    public int getProfundidadeAlcancada() {
        return profundidadeAlcancada;
    }

    public long getNos() {
        return nos;
    }

    // --- BUSCA ---
    private int negamax(Tabuleiro t, int profundidade, int alfa, int beta, int ply) {
        if ((++nos & 1023) == 0 && System.currentTimeMillis() > prazo) {
            abortado = true;
        }

        if (abortado) {
            return 0;
        }

        if (t.getMeioLances() >= 100 || t.repeticoes() >= 1) {
            return 0;
        }

        if (profundidade <= 0) {
            return quiescencia(t, alfa, beta);
        }

        List<Movimento> movimentos = t.movimentosLegais();
        if (movimentos.isEmpty()) {
            return t.emXeque() ? -MATE + ply : 0;
        }

        ordenar(t, movimentos);
        for (Movimento m : movimentos) {
            t.fazer(m);
            int valor = -negamax(t, profundidade - 1, -beta, -alfa, ply + 1);
            t.desfazer();
            if (abortado) {
                return 0;
            }

            if (valor >= beta) {
                return beta;
            }

            if (valor > alfa) {
                alfa = valor;
            }
        }
        return alfa;
    }

    private int quiescencia(Tabuleiro t, int alfa, int beta) {
        if ((++nos & 1023) == 0 && System.currentTimeMillis() > prazo) {
            abortado = true;
        }

        if (abortado) {
            return 0;
        }

        int parado = avaliar(t);
        if (parado >= beta) {
            return beta;
        }

        if (parado > alfa) {
            alfa = parado;
        }

        List<Movimento> capturas = t.capturasLegais();
        ordenar(t, capturas);
        for (Movimento m : capturas) {
            t.fazer(m);
            int valor = -quiescencia(t, -beta, -alfa);
            t.desfazer();
            if (abortado) {
                return 0;
            }

            if (valor >= beta) {
                return beta;
            }

            if (valor > alfa) {
                alfa = valor;
            }
        }
        return alfa;
    }

    // --- ORDENAÇÃO MVV-LVA ---
    private void ordenar(Tabuleiro t, List<Movimento> movimentos) {
        movimentos.sort(Comparator.comparingInt((Movimento m) -> pontuarOrdem(t, m)).reversed());
    }

    private int pontuarOrdem(Tabuleiro t, Movimento m) {
        int pontos = 0;
        if (t.ehCaptura(m)) {
            Peca vitima = m.enPassant() ? Peca.de(TipoPeca.PEAO, Cor.BRANCAS) : t.peca(m.destino());
            int atacante = t.peca(m.origem()).tipo().ordinal();
            pontos += 10_000 + (vitima.tipo().ordinal() + 1) * 10 - atacante;
        }

        if (m.promocao() != null) {
            pontos += 9_000 + m.promocao().valor() / 10;
        }
        return pontos;
    }

    // --- AVALIAÇÃO ---
    public static int avaliar(Tabuleiro t) {
        int materialBrancas = 0;
        int materialPretas = 0;
        boolean temDama = false;
        for (int i = 0; i < 64; i++) {
            Peca p = t.peca(i);
            if (p == null || p.tipo() == TipoPeca.REI || p.tipo() == TipoPeca.PEAO) {
                continue;
            }

            if (p.tipo() == TipoPeca.DAMA) {
                temDama = true;
            }
            if (p.cor() == Cor.BRANCAS) {
                materialBrancas += p.tipo().valor();
            } else {
                materialPretas += p.tipo().valor();
            }
        }
        boolean finalDeJogo = !temDama || (materialBrancas <= 1300 && materialPretas <= 1300);

        int pontos = 0;
        for (int i = 0; i < 64; i++) {
            Peca p = t.peca(i);
            if (p == null) {
                continue;
            }

            int linha = i / 8;
            int coluna = i % 8;
            int indice = p.cor() == Cor.BRANCAS ? (7 - linha) * 8 + coluna : linha * 8 + coluna;
            int[] tabela = p.tipo() == TipoPeca.REI && finalDeJogo ? TABELA_REI_FINAL : TABELAS[p.tipo().ordinal()];
            int valor = p.tipo().valor() + tabela[indice];
            pontos += p.cor() == Cor.BRANCAS ? valor : -valor;
        }
        return t.getVez() == Cor.BRANCAS ? pontos : -pontos;
    }
}

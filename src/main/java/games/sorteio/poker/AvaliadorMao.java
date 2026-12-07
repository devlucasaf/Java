package games.sorteio.poker;

import java.util.ArrayList;
import java.util.List;

public final class AvaliadorMao {

    private AvaliadorMao() {
    }

    public static ResultadoMao avaliar(List<Carta> cartas) {
        int n = cartas.size();
        if (n < 5 || n > 7) {
            throw new IllegalArgumentException("A avaliação exige de 5 a 7 cartas, recebeu " + n);
        }

        Carta[] mao = new Carta[5];
        Carta[] melhorMao = null;
        int melhor = -1;

        for (int a = 0; a < n - 4; a++) {
            for (int b = a + 1; b < n - 3; b++) {
                for (int c = b + 1; c < n - 2; c++) {
                    for (int d = c + 1; d < n - 1; d++) {
                        for (int e = d + 1; e < n; e++) {
                            mao[0] = cartas.get(a);
                            mao[1] = cartas.get(b);
                            mao[2] = cartas.get(c);
                            mao[3] = cartas.get(d);
                            mao[4] = cartas.get(e);
                            int pontos = pontuarCinco(mao);
                            if (pontos > melhor) {
                                melhor = pontos;
                                melhorMao = mao.clone();
                            }
                        }
                    }
                }
            }
        }

        List<Carta> ordenadas = new ArrayList<>(List.of(melhorMao));
        ordenadas.sort((x, y) -> y.valor().peso() - x.valor().peso());
        return new ResultadoMao(CategoriaMao.values()[melhor >>> 20], melhor, List.copyOf(ordenadas));
    }

    public static int pontuar(List<Carta> cartas) {
        return avaliar(cartas).pontuacao();
    }

    // --- MÃO DE 5 CARTAS ---
    public static int pontuarCinco(Carta[] mao) {
        int[] contagem = new int[15];
        boolean flush = true;
        for (int i = 0; i < 5; i++) {
            contagem[mao[i].valor().peso()]++;
            if (mao[i].naipe() != mao[0].naipe()) {
                flush = false;
            }
        }

        int altaSequencia = alturaSequencia(contagem);
        if (altaSequencia > 0 && flush) {
            CategoriaMao c = altaSequencia == 14 ? CategoriaMao.ROYAL_STRAIGHT_FLUSH : CategoriaMao.STRAIGHT_FLUSH;
            return codificar(c, altaSequencia);
        }

        int[] desempate = new int[5];
        int k = 0;
        for (int vezes = 4; vezes >= 1; vezes--) {
            for (int peso = 14; peso >= 2; peso--) {
                if (contagem[peso] == vezes) {
                    desempate[k++] = peso;
                }
            }
        }

        int maiorGrupo = contagem[desempate[0]];
        int segundoGrupo = k > 1 ? contagem[desempate[1]] : 0;
        if (maiorGrupo == 4) {
            return codificar(CategoriaMao.QUADRA, desempate[0], desempate[1]);
        }

        if (maiorGrupo == 3 && segundoGrupo == 2) {
            return codificar(CategoriaMao.FULL_HOUSE, desempate[0], desempate[1]);
        }

        if (flush) {
            return codificar(CategoriaMao.FLUSH, desempate);
        }

        if (altaSequencia > 0) {
            return codificar(CategoriaMao.SEQUENCIA, altaSequencia);
        }

        if (maiorGrupo == 3) {
            return codificar(CategoriaMao.TRINCA, desempate[0], desempate[1], desempate[2]);
        }

        if (maiorGrupo == 2 && segundoGrupo == 2) {
            return codificar(CategoriaMao.DOIS_PARES, desempate[0], desempate[1], desempate[2]);
        }

        if (maiorGrupo == 2) {
            return codificar(CategoriaMao.PAR, desempate[0], desempate[1], desempate[2], desempate[3]);
        }
        return codificar(CategoriaMao.CARTA_ALTA, desempate);
    }

    private static int alturaSequencia(int[] contagem) {
        for (int alta = 14; alta >= 6; alta--) {
            if (contagem[alta] == 1 && contagem[alta - 1] == 1 && contagem[alta - 2] == 1
                    && contagem[alta - 3] == 1 && contagem[alta - 4] == 1) {
                return alta;
            }
        }

        if (contagem[14] == 1 && contagem[2] == 1 && contagem[3] == 1 && contagem[4] == 1 && contagem[5] == 1) {
            return 5;
        }
        return 0;
    }

    private static int codificar(CategoriaMao categoria, int... valores) {
        int pontos = categoria.ordinal();
        for (int i = 0; i < 5; i++) {
            pontos = (pontos << 4) | (i < valores.length ? valores[i] : 0);
        }
        return pontos;
    }
}

package games.sorteio.poker;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EstrategiaBot {

    public static final int SIMULACOES = 300;

    public record Decisao(Acao acao, int valorTotal) {
    }

    private final Random random;
    private final int    bigBlind;

    public EstrategiaBot(Random random, int bigBlind) {
        this.random = random;
        this.bigBlind = bigBlind;
    }

    // --- EQUIDADE POR MONTE CARLO ---
    public double equidade(List<Carta> mao, List<Carta> mesa, int oponentes) {
        List<Carta> resto = Baralho.todas();
        resto.removeAll(mao);
        resto.removeAll(mesa);
        Carta[] deck = resto.toArray(new Carta[0]);
        int faltamMesa = 5 - mesa.size();
        int necessarias = oponentes * 2 + faltamMesa;

        double vitorias = 0;
        List<Carta> mesaCompleta = new ArrayList<>(5);
        List<Carta> cartas = new ArrayList<>(7);
        for (int s = 0; s < SIMULACOES; s++) {
            for (int k = 0; k < necessarias; k++) {
                int troca = k + random.nextInt(deck.length - k);
                Carta tmp = deck[k];
                deck[k] = deck[troca];
                deck[troca] = tmp;
            }

            mesaCompleta.clear();
            mesaCompleta.addAll(mesa);
            for (int k = 0; k < faltamMesa; k++) {
                mesaCompleta.add(deck[oponentes * 2 + k]);
            }

            cartas.clear();
            cartas.addAll(mao);
            cartas.addAll(mesaCompleta);
            int minha = AvaliadorMao.pontuar(cartas);

            boolean perdeu = false;
            int empates = 0;
            for (int o = 0; o < oponentes && !perdeu; o++) {
                cartas.clear();
                cartas.add(deck[o * 2]);
                cartas.add(deck[o * 2 + 1]);
                cartas.addAll(mesaCompleta);
                int dele = AvaliadorMao.pontuar(cartas);
                if (dele > minha) {
                    perdeu = true;
                } else if (dele == minha) {
                    empates++;
                }
            }

            if (!perdeu) {
                vitorias += 1.0 / (empates + 1);
            }
        }
        return vitorias / SIMULACOES;
    }

    // --- DECISÃO ---
    public Decisao decidir(Jogador bot, List<Carta> mesa, int oponentes, int pote, int apostaAtual,
                           int aumentoMinimo, boolean podeAumentar) {
        double eq = equidade(bot.getMao(), mesa, oponentes);
        int paraPagar = apostaAtual - bot.getApostaRodada();
        int maximo = bot.getApostaRodada() + bot.getFichas();
        double base = 1.0 / (oponentes + 1);
        double sorte = random.nextDouble();
        podeAumentar &= maximo > apostaAtual;

        if (podeAumentar && eq > base + 0.25 && sorte < 0.8) {
            int aumento = Math.max(aumentoMinimo, eq > base + 0.4 ? pote : pote / 2);
            return new Decisao(Acao.AUMENTAR, Math.min(maximo, apostaAtual + aumento));
        }

        if (paraPagar == 0) {
            boolean blefe = sorte < 0.08;
            if (podeAumentar && (eq > base + 0.1 && sorte < 0.5 || blefe)) {
                int aumento = Math.max(aumentoMinimo, pote / 2);
                return new Decisao(Acao.AUMENTAR, Math.min(maximo, apostaAtual + aumento));
            }
            return new Decisao(Acao.PASSAR, apostaAtual);
        }

        double oddsPote = paraPagar / (double) (pote + paraPagar);
        double pressao = 0.25 * Math.min(1.0, paraPagar / (double) Math.max(1, bot.getFichas()));
        boolean barato = paraPagar <= bigBlind && eq > base * 0.8;
        if (eq >= oddsPote + 0.03 + pressao || barato) {
            return new Decisao(Acao.PAGAR, apostaAtual);
        }
        return new Decisao(Acao.DESISTIR, 0);
    }
}

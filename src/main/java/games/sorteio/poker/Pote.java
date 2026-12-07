package games.sorteio.poker;

import java.util.ArrayList;
import java.util.List;

public record Pote(int montante, List<Jogador> elegiveis) {

    public static List<Pote> calcular(List<Jogador> jogadores) {
        List<Integer> niveis = jogadores.stream()
                .filter(j -> j.emJogo() && j.getTotalApostado() > 0)
                .map(Jogador::getTotalApostado)
                .distinct()
                .sorted()
                .toList();

        List<Pote> potes = new ArrayList<>();
        int anterior = 0;
        for (int i = 0; i < niveis.size(); i++) {
            int nivel = niveis.get(i);
            boolean ultimo = i == niveis.size() - 1;
            int montante = 0;
            for (Jogador j : jogadores) {
                int teto = ultimo ? Integer.MAX_VALUE : nivel;
                montante += Math.max(0, Math.min(j.getTotalApostado(), teto) - anterior);
            }

            List<Jogador> elegiveis = jogadores.stream()
                    .filter(j -> j.emJogo() && j.getTotalApostado() >= nivel)
                    .toList();
            if (!potes.isEmpty() && potes.get(potes.size() - 1).elegiveis().equals(elegiveis)) {
                Pote anteriorPote = potes.remove(potes.size() - 1);
                montante += anteriorPote.montante();
            }

            if (montante > 0) {
                potes.add(new Pote(montante, elegiveis));
            }
            anterior = nivel;
        }
        return potes;
    }
}

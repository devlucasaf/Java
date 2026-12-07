package games.sorteio.poker;

import java.util.List;

public record ResultadoMao(CategoriaMao categoria, int pontuacao, List<Carta> cartas) implements Comparable<ResultadoMao> {

    @Override
    public int compareTo(ResultadoMao outro) {
        return Integer.compare(pontuacao, outro.pontuacao);
    }

    public String descricao() {
        return categoria.nome() + " " + cartas;
    }

    @Override
    public String toString() {
        return descricao();
    }
}

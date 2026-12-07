package games.sorteio.poker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Baralho {

    private final List<Carta> cartas = new ArrayList<>();
    private final Random      random;

    public Baralho() {
        this(new Random());
    }

    public Baralho(long semente) {
        this(new Random(semente));
    }

    public Baralho(Random random) {
        this.random = random;
        reiniciar();
    }

    public static List<Carta> todas() {
        List<Carta> lista = new ArrayList<>(52);
        for (Naipe n : Naipe.values()) {
            for (Valor v : Valor.values()) {
                lista.add(new Carta(v, n));
            }
        }
        return lista;
    }

    public void reiniciar() {
        cartas.clear();
        cartas.addAll(todas());
        Collections.shuffle(cartas, random);
    }

    public Carta comprar() {
        if (cartas.isEmpty()) {
            throw new IllegalStateException("Baralho vazio.");
        }
        return cartas.remove(cartas.size() - 1);
    }

    public int restantes() {
        return cartas.size();
    }
}

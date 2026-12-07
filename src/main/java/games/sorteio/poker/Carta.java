package games.sorteio.poker;

import java.util.ArrayList;
import java.util.List;

public record Carta(Valor valor, Naipe naipe) {

    public static Carta de(String texto) {
        String t = texto.trim();
        return new Carta(Valor.deSimbolo(t.substring(0, t.length() - 1)), Naipe.deLetra(t.charAt(t.length() - 1)));
    }

    public static List<Carta> lista(String texto) {
        List<Carta> cartas = new ArrayList<>();
        for (String parte : texto.trim().split("\\s+")) {
            cartas.add(de(parte));
        }
        return cartas;
    }

    @Override
    public String toString() {
        return valor.simbolo() + naipe.simbolo();
    }
}

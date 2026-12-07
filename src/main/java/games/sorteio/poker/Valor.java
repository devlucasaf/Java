package games.sorteio.poker;

public enum Valor {
    DOIS(2, "2"),
    TRES(3, "3"),
    QUATRO(4, "4"),
    CINCO(5, "5"),
    SEIS(6, "6"),
    SETE(7, "7"),
    OITO(8, "8"),
    NOVE(9, "9"),
    DEZ(10, "10"),
    VALETE(11, "J"),
    DAMA(12, "Q"),
    REI(13, "K"),
    AS(14, "A");

    private final int    peso;
    private final String simbolo;

    Valor(int peso, String simbolo) {
        this.peso = peso;
        this.simbolo = simbolo;
    }

    public int peso() {
        return peso;
    }

    public String simbolo() {
        return simbolo;
    }

    public static Valor deSimbolo(String texto) {
        String t = texto.toUpperCase();
        if (t.equals("T")) {
            return DEZ;
        }

        for (Valor v : values()) {
            if (v.simbolo.equals(t)) {
                return v;
            }
        }
        throw new IllegalArgumentException("Valor inválido: " + texto);
    }
}

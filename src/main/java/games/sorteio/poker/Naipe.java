package games.sorteio.poker;

public enum Naipe {
    ESPADAS('♠', 'E'),
    COPAS('♥', 'C'),
    OUROS('♦', 'O'),
    PAUS('♣', 'P');

    private final char simbolo;
    private final char letra;

    Naipe(char simbolo, char letra) {
        this.simbolo = simbolo;
        this.letra = letra;
    }

    public char simbolo() {
        return simbolo;
    }

    public static Naipe deLetra(char letra) {
        char maiuscula = Character.toUpperCase(letra);
        for (Naipe n : values()) {
            if (n.letra == maiuscula || n.simbolo == letra) {
                return n;
            }
        }
        throw new IllegalArgumentException("Naipe inválido: " + letra);
    }
}

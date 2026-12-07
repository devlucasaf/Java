package games.arcade.tetris;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SacolaAleatoria {

    private final Random            aleatorio;
    private final List<Tetromino>   sacola = new ArrayList<>();

    public SacolaAleatoria(Random aleatorio) {
        this.aleatorio = aleatorio;
    }

    public Tetromino proxima() {
        if (sacola.isEmpty()) {
            Collections.addAll(sacola, Tetromino.values());
            Collections.shuffle(sacola, aleatorio);
        }

        return sacola.remove(0);
    }
}

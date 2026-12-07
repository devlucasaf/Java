package application.simuladores.automatocelular;

public enum Padrao {

    PLANADOR("Planador", new String[] {
            ".O.",
            "..O",
            "OOO"
    }),

    PULSAR("Pulsar", new String[] {
            "..OOO...OOO..",
            ".............",
            "O....O.O....O",
            "O....O.O....O",
            "O....O.O....O",
            "..OOO...OOO..",
            ".............",
            "..OOO...OOO..",
            "O....O.O....O",
            "O....O.O....O",
            "O....O.O....O",
            ".............",
            "..OOO...OOO.."
    }),

    CANHAO_DE_GOSPER("Canhão de planadores de Gosper", new String[] {
            "........................O...........",
            "......................O.O...........",
            "............OO......OO............OO",
            "...........O...O....OO............OO",
            "OO........O.....O...OO..............",
            "OO........O...O.OO....O.O...........",
            "..........O.....O.......O...........",
            "...........O...O....................",
            "............OO......................"
    }),

    BOLOTA("Bolota (acorn)", new String[] {
            ".O.....",
            "...O...",
            "OO..OOO"
    });

    private final String    nome;
    private final String[]  desenho;

    Padrao(String nome, String[] desenho) {
        this.nome = nome;
        this.desenho = desenho;
    }

    public String getNome() {
        return nome;
    }

    public String[] getDesenho() {
        return desenho.clone();
    }

    public int altura() {
        return desenho.length;
    }

    public int largura() {
        int maior = 0;
        for (String linha : desenho) {
            maior = Math.max(maior, linha.length());
        }
        return maior;
    }
}

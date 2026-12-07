package games.tabuleiro.xadrez;

import java.util.List;

public class Perft {

    public static final String FEN_KIWIPETE = "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";

    private record Caso(String nome, String fen, long[] esperados) {
    }

    public static void main(String[] args) {
        List<Caso> casos = List.of(
                new Caso("Posição inicial", Tabuleiro.FEN_INICIAL, new long[]{20, 400, 8902, 197281}),
                new Caso("Kiwipete", FEN_KIWIPETE, new long[]{48, 2039, 97862})
        );

        boolean tudoOk = true;
        System.out.println("=== PERFT ===");
        for (Caso caso : casos) {
            Tabuleiro t = Tabuleiro.deFen(caso.fen());
            System.out.println("\n" + caso.nome() + " (" + caso.fen() + ")");
            for (int profundidade = 1; profundidade <= caso.esperados().length; profundidade++) {
                long inicio = System.nanoTime();
                long nos = perft(t, profundidade);
                long ms = (System.nanoTime() - inicio) / 1_000_000;
                long esperado = caso.esperados()[profundidade - 1];
                boolean ok = nos == esperado;
                tudoOk &= ok;
                System.out.printf("  profundidade %d: %,d (esperado %,d) %s  [%d ms]%n",
                        profundidade, nos, esperado, ok ? "OK" : "FALHOU", ms);
            }

            if (!t.paraFen().equals(Tabuleiro.deFen(caso.fen()).paraFen())) {
                tudoOk = false;
                System.out.println("  Tabuleiro não foi restaurado após o perft!");
            }
        }

        System.out.println("\n=== IA (jogada a partir da posição inicial, limite 1500 ms) ===");
        Tabuleiro inicial = new Tabuleiro();
        IA ia = new IA();
        long inicio = System.currentTimeMillis();
        Movimento escolhido = ia.melhorMovimento(inicial, 1500);
        long ms = System.currentTimeMillis() - inicio;
        boolean legal = escolhido != null && inicial.movimentosLegais().contains(escolhido);
        tudoOk &= legal && ms < 3000;
        System.out.printf("  IA escolheu %s em %d ms (profundidade %d, %,d nós) -> %s%n",
                escolhido, ms, ia.getProfundidadeAlcancada(), ia.getNos(), legal ? "legal" : "ILEGAL");

        System.out.println(tudoOk ? "\nTODOS OS TESTES OK" : "\nHOUVE FALHAS");
        if (!tudoOk) {
            System.exit(1);
        }
    }

    public static long perft(Tabuleiro t, int profundidade) {
        List<Movimento> movimentos = t.movimentosLegais();
        if (profundidade == 1) {
            return movimentos.size();
        }

        long total = 0;
        for (Movimento m : movimentos) {
            t.fazer(m);
            total += perft(t, profundidade - 1);
            t.desfazer();
        }
        return total;
    }
}

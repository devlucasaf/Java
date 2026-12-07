package games.sorteio.poker;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TesteAvaliador {

    private static int testes;
    private static int falhas;

    public static void main(String[] args) {
        System.out.println("=== TESTES DO AVALIADOR DE MÃOS ===");

        // --- CATEGORIAS ---
        categoria("AE KE QE JE 10E", CategoriaMao.ROYAL_STRAIGHT_FLUSH);
        categoria("5C 4C 3C 2C AC", CategoriaMao.STRAIGHT_FLUSH);
        categoria("9O 9C 9E 9P 2C", CategoriaMao.QUADRA);
        categoria("3O 3C 3E 2P 2C", CategoriaMao.FULL_HOUSE);
        categoria("2C 5C 9C JC KC", CategoriaMao.FLUSH);
        categoria("5E 6C 7O 8P 9E", CategoriaMao.SEQUENCIA);
        categoria("AE 2C 3O 4P 5E", CategoriaMao.SEQUENCIA);
        categoria("7E 7C 7O KP 2E", CategoriaMao.TRINCA);
        categoria("7E 7C KO KP 2E", CategoriaMao.DOIS_PARES);
        categoria("7E 7C QO KP 2E", CategoriaMao.PAR);
        categoria("7E 9C QO KP 2E", CategoriaMao.CARTA_ALTA);
        categoria("QE KC AO 2P 3E", CategoriaMao.CARTA_ALTA);

        // --- COMPARAÇÕES ENTRE CATEGORIAS ---
        maior("flush vence sequência", "2C 5C 9C JC KC", "5E 6C 7O 8P 9E");
        maior("full house vence flush", "3O 3C 3E 2P 2C", "2C 5C 9C JC KC");
        maior("quadra vence full house", "2O 2C 2E 2P 3C", "AO AC AE KP KC");
        maior("straight flush vence quadra", "5C 4C 3C 2C AC", "AO AC AE AP KC");
        maior("royal vence straight flush", "AE KE QE JE 10E", "KC QC JC 10C 9C");
        maior("trinca vence dois pares", "2E 2C 2O 5P 7E", "AE AC KO KP QE");
        maior("sequência vence trinca", "AE 2C 3O 4P 5E", "AE AC AO KP QE");

        // --- DESEMPATES ---
        maior("sequência de 6 vence a roda (A-5)", "2E 3C 4O 5P 6E", "AE 2C 3O 4P 5C");
        maior("sequência A-alta vence K-alta", "AE KC QO JP 10E", "KE QC JO 10P 9C");
        maior("par com kicker maior", "AE AC KO 7P 3E", "AO AP QO 7E 3C");
        maior("par com último kicker maior", "AE AC KO 7P 4E", "AO AP KC 7E 3C");
        maior("dois pares: par alto decide", "AE AC 2O 2P 3E", "KE KC QO QP AC");
        maior("dois pares: par baixo decide", "AE AC 3O 3P 2E", "AO AP 2C 2E KC");
        maior("dois pares: kicker decide", "AE AC 3O 3P 5E", "AO AP 3C 3E 4C");
        maior("full house: trinca decide", "3O 3C 3E 2P 2C", "2O 2C 2E AP AC");
        maior("flush: quinta carta decide", "AC KC 9C 7C 3C", "AO KO 9O 7O 2O");
        maior("quadra: kicker decide", "9O 9C 9E 9P KC", "9O 9C 9E 9P QC");
        maior("carta alta: kicker decide", "AE KC 9O 7P 3E", "AO KO 9C 7E 2C");
        empate("par com mesmos kickers empata", "AE AC KO 7P 3E", "AO AP KC 7C 3O");
        empate("flushes iguais em naipes diferentes empatam", "AC KC 9C 7C 3C", "AO KO 9O 7O 3O");

        // --- MELHOR 5 DE 7 ---
        categoria("AE AC 2O 3P 4E 5C 9O", CategoriaMao.SEQUENCIA);
        categoria("AE 2E 3E 4E 5E 6E KC", CategoriaMao.STRAIGHT_FLUSH);
        categoria("AC KC 2C 3C 4C 5O 9P", CategoriaMao.FLUSH);
        categoria("3O 3C 3E 2P 2C 2E 9O", CategoriaMao.FULL_HOUSE);
        categoria("AE AC KO KP QE QC 2O", CategoriaMao.DOIS_PARES);
        igual("roda com 6 usa sequência de 6", "AE 2C 3O 4P 5E 6C KO", "2E 3C 4O 5P 6E");
        igual("três pares usam os dois maiores e melhor kicker", "AE AC KO KP QE QC 2O", "AE AC KO KP QE");
        igual("duas trincas formam full house com a maior", "9O 9C 9E 5P 5E 5C 2O", "9O 9C 9E 5P 5E");

        // --- MESA JOGA (POTE DIVIDIDO) ---
        String mesa = "AE KE QE JE 10E";
        empate("royal na mesa divide o pote", mesa + " 2C 3C", mesa + " 9O 4P");
        empate("sequência na mesa divide o pote", "5E 6C 7O 8P 9E 2C 2O", "5E 6C 7O 8P 9E 3C 3O");
        maior("carta maior na mão melhora a sequência da mesa", "5E 6C 7O 8P 9E 10C 2O", "5E 6C 7O 8P 9E 3C 3O");

        testarPotes();
        testarEquidade();

        System.out.printf("%n%d testes, %d falha(s).%n", testes, falhas);
        if (falhas > 0) {
            System.out.println("FALHOU");
            System.exit(1);
        }
        System.out.println("OK");
    }

    // --- POTES LATERAIS ---
    private static void testarPotes() {
        Jogador a = new Jogador("A", false, 0);
        Jogador b = new Jogador("B", false, 0);
        Jogador c = new Jogador("C", false, 0);
        Jogador d = new Jogador("D", false, 0);

        a.definirAposta(100, false);
        b.definirAposta(300, false);
        c.definirAposta(300, false);
        d.definirAposta(50, true);

        List<Pote> potes = Pote.calcular(List.of(a, b, c, d));
        verificar("potes: dois potes", potes.size() == 2);
        verificar("potes: principal = 350 com A, B, C", potes.get(0).montante() == 350
                && potes.get(0).elegiveis().equals(List.of(a, b, c)));
        verificar("potes: lateral = 400 com B, C", potes.get(1).montante() == 400
                && potes.get(1).elegiveis().equals(List.of(b, c)));

        Jogador e = new Jogador("E", false, 0);
        Jogador f = new Jogador("F", false, 0);
        e.definirAposta(500, false);
        f.definirAposta(200, false);
        List<Pote> devolucao = Pote.calcular(List.of(e, f));
        verificar("potes: excesso não pago volta ao apostador", devolucao.size() == 2
                && devolucao.get(0).montante() == 400 && devolucao.get(1).montante() == 300
                && devolucao.get(1).elegiveis().equals(List.of(e)));
    }

    // --- EQUIDADE MONTE CARLO ---
    private static void testarEquidade() {
        EstrategiaBot bot = new EstrategiaBot(new Random(42), 20);
        double ases = bot.equidade(Carta.lista("AE AC"), new ArrayList<>(), 1);
        double ruim = bot.equidade(Carta.lista("7E 2C"), new ArrayList<>(), 1);
        double nuts = bot.equidade(Carta.lista("AE KE"), Carta.lista("QE JE 10E"), 3);
        System.out.printf("  equidade AA vs 1: %.2f | 72o vs 1: %.2f | royal feito vs 3: %.2f%n", ases, ruim, nuts);
        verificar("equidade: AA pré-flop heads-up ~85%", ases > 0.75 && ases < 0.93);
        verificar("equidade: 72o pré-flop heads-up ~35%", ruim > 0.25 && ruim < 0.45);
        verificar("equidade: royal feito = 100%", nuts == 1.0);
    }

    // --- AUXILIARES ---
    private static ResultadoMao avaliar(String cartas) {
        return AvaliadorMao.avaliar(Carta.lista(cartas));
    }

    private static void categoria(String cartas, CategoriaMao esperada) {
        ResultadoMao r = avaliar(cartas);
        verificar(cartas + " é " + esperada.nome() + " (obtido: " + r.descricao() + ")", r.categoria() == esperada);
    }

    private static void maior(String nome, String vencedora, String perdedora) {
        verificar(nome, avaliar(vencedora).compareTo(avaliar(perdedora)) > 0);
    }

    private static void empate(String nome, String m1, String m2) {
        verificar(nome, avaliar(m1).compareTo(avaliar(m2)) == 0);
    }

    private static void igual(String nome, String sete, String cinco) {
        verificar(nome, avaliar(sete).pontuacao() == avaliar(cinco).pontuacao());
    }

    private static void verificar(String nome, boolean condicao) {
        testes++;
        if (!condicao) {
            falhas++;
            System.out.println("  FALHA: " + nome);
        }
    }
}

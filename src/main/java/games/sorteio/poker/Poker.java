package games.sorteio.poker;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

public class Poker {

    private static final int FICHAS_INICIAIS = 1000;
    private static final int SMALL_BLIND     = 10;
    private static final int BIG_BLIND       = 20;

    private final Random        random;
    private final Scanner       scanner = new Scanner(System.in);
    private final Baralho       baralho;
    private final EstrategiaBot estrategia;
    private final List<Jogador> jogadores = new ArrayList<>();
    private final List<Carta>   mesa      = new ArrayList<>();
    private final Jogador       humano;

    private int     dealer = -1;
    private int     apostaAtual;
    private int     aumentoMinimo;
    private int     numeroMao;
    private boolean sair;

    public Poker(long semente) {
        random = new Random(semente);
        baralho = new Baralho(random);
        estrategia = new EstrategiaBot(random, BIG_BLIND);
        humano = new Jogador("Você", true, FICHAS_INICIAIS);
        jogadores.add(humano);
        jogadores.add(new Jogador("Ana", false, FICHAS_INICIAIS));
        jogadores.add(new Jogador("Beto", false, FICHAS_INICIAIS));
        jogadores.add(new Jogador("Carla", false, FICHAS_INICIAIS));
    }

    public static void main(String[] args) {
        long semente = System.nanoTime();
        if (args.length > 0) {
            try {
                semente = Long.parseLong(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Semente inválida, usando aleatória.");
            }
        }
        new Poker(semente).jogar();
    }

    // --- PARTIDA ---
    private void jogar() {
        System.out.println("=== TEXAS HOLD'EM === Você contra 3 bots");
        System.out.printf("Fichas iniciais: %d | Blinds: %d/%d%n", FICHAS_INICIAIS, SMALL_BLIND, BIG_BLIND);

        while (!sair && humano.getFichas() > 0 && comFichas() > 1) {
            jogarMao();
            if (sair) {
                break;
            }

            mostrarFichas();
            for (Jogador j : jogadores) {
                if (j.isParticipando() && j.getFichas() == 0) {
                    System.out.println(j.getNome() + " foi eliminado(a)!");
                }
            }

            if (humano.getFichas() > 0 && comFichas() > 1) {
                System.out.print("\nEnter para a próxima mão (ou 's' para sair): ");
                if (!scanner.hasNextLine() || scanner.nextLine().trim().equalsIgnoreCase("s")) {
                    sair = true;
                }
            }
        }

        System.out.println();
        if (humano.getFichas() == 0) {
            System.out.println("Você ficou sem fichas. Fim de jogo!");
        } else if (comFichas() == 1) {
            System.out.println("PARABÉNS! Você ganhou todas as fichas da mesa!");
        } else {
            System.out.println("Você saiu da mesa com " + humano.getFichas() + " fichas.");
        }
    }

    private void jogarMao() {
        numeroMao++;
        mesa.clear();
        baralho.reiniciar();
        for (Jogador j : jogadores) {
            j.novaMao();
        }

        dealer = proximoParticipante(dealer);
        boolean doisJogadores = comFichas() == 2;
        int pequeno = doisJogadores ? dealer : proximoParticipante(dealer);
        int grande = proximoParticipante(pequeno);

        System.out.printf("%n========== MÃO %d | Dealer: %s ==========%n", numeroMao, jogadores.get(dealer).getNome());
        postarBlind(jogadores.get(pequeno), SMALL_BLIND, "small blind");
        postarBlind(jogadores.get(grande), BIG_BLIND, "big blind");

        for (int rodada = 0; rodada < 2; rodada++) {
            for (Jogador j : jogadores) {
                if (j.isParticipando()) {
                    j.getMao().add(baralho.comprar());
                }
            }
        }
        System.out.println("Suas cartas: " + humano.getMao());

        apostaAtual = BIG_BLIND;
        aumentoMinimo = BIG_BLIND;
        rodadaDeApostas("PRÉ-FLOP", proximoParticipante(grande));

        String[] nomes = {"FLOP", "TURN", "RIVER"};
        int[] quantidades = {3, 1, 1};
        for (int i = 0; i < 3 && !sair && emJogo() > 1; i++) {
            for (Jogador j : jogadores) {
                j.novaRodada();
            }
            apostaAtual = 0;
            aumentoMinimo = BIG_BLIND;
            baralho.comprar();
            for (int k = 0; k < quantidades[i]; k++) {
                mesa.add(baralho.comprar());
            }

            System.out.printf("%n--- %s: %s ---%n", nomes[i], mesa);
            rodadaDeApostas(nomes[i], proximoParticipante(dealer));
        }

        if (sair) {
            return;
        }

        if (emJogo() == 1) {
            Jogador vencedor = jogadores.stream().filter(Jogador::emJogo).findFirst().orElseThrow();
            int pote = poteTotal();
            vencedor.receber(pote);
            System.out.printf("%n%s leva o pote de %d (todos os outros desistiram).%n", vencedor.getNome(), pote);
            return;
        }
        showdown();
    }

    private void postarBlind(Jogador j, int valor, String nome) {
        int pago = j.apostar(valor);
        System.out.printf("%s posta o %s de %d%s.%n", j.getNome(), nome, pago, j.getFichas() == 0 ? " (all-in)" : "");
    }

    // --- APOSTAS ---
    private void rodadaDeApostas(String nome, int primeiro) {
        Set<Integer> pendentes = new LinkedHashSet<>();
        for (int i = 0; i < jogadores.size(); i++) {
            if (jogadores.get(i).podeAgir()) {
                pendentes.add(i);
            }
        }

        if (pendentes.size() == 1) {
            Jogador unico = jogadores.get(pendentes.iterator().next());
            if (unico.getApostaRodada() >= apostaAtual) {
                return;
            }
        }

        int i = primeiro;
        while (!pendentes.isEmpty() && emJogo() > 1 && !sair) {
            if (pendentes.remove(i)) {
                Jogador j = jogadores.get(i);
                if (agir(j)) {
                    for (int k = 0; k < jogadores.size(); k++) {
                        if (k != i && jogadores.get(k).podeAgir()) {
                            pendentes.add(k);
                        }
                    }
                }
            }
            i = (i + 1) % jogadores.size();
        }
    }

    // Retorna true se a aposta foi aumentada (reabre a ação para os demais).
    // Simplificação: um all-in menor que o aumento mínimo também reabre a ação.
    private boolean agir(Jogador j) {
        int paraPagar = apostaAtual - j.getApostaRodada();
        boolean outrosAgem = jogadores.stream().anyMatch(o -> o != j && o.podeAgir());
        EstrategiaBot.Decisao decisao = j.isHumano()
                ? decisaoHumano(j, paraPagar, outrosAgem)
                : estrategia.decidir(j, mesa, emJogo() - 1, poteTotal(), apostaAtual, aumentoMinimo, outrosAgem);
        if (sair) {
            return false;
        }

        switch (decisao.acao()) {
            case DESISTIR -> {
                j.desistir();
                System.out.println(j.getNome() + " desiste.");
            }
            case PASSAR -> System.out.println(j.getNome() + " passa.");
            case PAGAR -> {
                int pago = j.apostar(paraPagar);
                System.out.printf("%s paga %d%s.%n", j.getNome(), pago, j.getFichas() == 0 ? " (all-in)" : "");
            }
            case AUMENTAR -> {
                int total = decisao.valorTotal();
                j.apostar(total - j.getApostaRodada());
                total = j.getApostaRodada();
                if (total <= apostaAtual) {
                    System.out.printf("%s paga %d (all-in).%n", j.getNome(), total);
                    return false;
                }

                aumentoMinimo = Math.max(aumentoMinimo, total - apostaAtual);
                apostaAtual = total;
                System.out.printf("%s aumenta para %d%s.%n", j.getNome(), total, j.getFichas() == 0 ? " (all-in)" : "");
                return true;
            }
        }
        return false;
    }

    private EstrategiaBot.Decisao decisaoHumano(Jogador j, int paraPagar, boolean outrosAgem) {
        int maximo = j.getApostaRodada() + j.getFichas();
        int minimoAumento = Math.min(maximo, apostaAtual + aumentoMinimo);
        boolean podeAumentar = outrosAgem && maximo > apostaAtual;

        while (true) {
            System.out.printf("%nMesa: %s | Pote: %d | Suas cartas: %s | Suas fichas: %d%n",
                    mesa.isEmpty() ? "-" : mesa, poteTotal(), j.getMao(), j.getFichas());
            StringBuilder opcoes = new StringBuilder("[d] desistir  ");
            opcoes.append(paraPagar == 0 ? "[p] passar  " : "[p] pagar " + Math.min(paraPagar, j.getFichas()) + "  ");
            if (podeAumentar && maximo > minimoAumento) {
                opcoes.append("[a] aumentar (").append(minimoAumento).append("-").append(maximo).append(")  ");
            }
            if (podeAumentar || paraPagar > 0) {
                opcoes.append("[t] all-in (").append(maximo).append(")  ");
            }
            opcoes.append("[s] sair");
            System.out.println(opcoes);
            System.out.print("Sua ação: ");

            if (!scanner.hasNextLine()) {
                sair = true;
                return new EstrategiaBot.Decisao(Acao.DESISTIR, 0);
            }

            String entrada = scanner.nextLine().trim().toLowerCase();
            switch (entrada) {
                case "d" -> {
                    return new EstrategiaBot.Decisao(Acao.DESISTIR, 0);
                }
                case "p" -> {
                    return new EstrategiaBot.Decisao(paraPagar == 0 ? Acao.PASSAR : Acao.PAGAR, apostaAtual);
                }
                case "t" -> {
                    if (podeAumentar || paraPagar > 0) {
                        return maximo > apostaAtual
                                ? new EstrategiaBot.Decisao(Acao.AUMENTAR, maximo)
                                : new EstrategiaBot.Decisao(Acao.PAGAR, apostaAtual);
                    }
                }
                case "a" -> {
                    if (podeAumentar && maximo > minimoAumento) {
                        Integer valor = lerAumento(minimoAumento, maximo);
                        if (valor != null) {
                            return new EstrategiaBot.Decisao(Acao.AUMENTAR, valor);
                        }
                        continue;
                    }
                }
                case "s" -> {
                    sair = true;
                    return new EstrategiaBot.Decisao(Acao.DESISTIR, 0);
                }
                default -> { }
            }
            System.out.println("Opção inválida, tente novamente.");
        }
    }

    private Integer lerAumento(int minimo, int maximo) {
        System.out.printf("Aumentar para quanto (total na rodada, %d a %d)? ", minimo, maximo);
        if (!scanner.hasNextLine()) {
            sair = true;
            return null;
        }

        try {
            int valor = Integer.parseInt(scanner.nextLine().trim());
            if (valor >= minimo && valor <= maximo) {
                return valor;
            }
        } catch (NumberFormatException e) {
            // tratado abaixo
        }
        System.out.println("Valor inválido.");
        return null;
    }

    // --- SHOWDOWN ---
    private void showdown() {
        while (mesa.size() < 5) {
            mesa.add(baralho.comprar());
        }

        System.out.println("\n=== SHOWDOWN === Mesa: " + mesa);
        List<ResultadoMao> resultados = new ArrayList<>();
        for (Jogador j : jogadores) {
            ResultadoMao r = null;
            if (j.emJogo()) {
                List<Carta> cartas = new ArrayList<>(j.getMao());
                cartas.addAll(mesa);
                r = AvaliadorMao.avaliar(cartas);
                System.out.printf("%-6s %s -> %s%n", j.getNome(), j.getMao(), r.descricao());
            }
            resultados.add(r);
        }

        List<Pote> potes = Pote.calcular(jogadores);
        for (int p = 0; p < potes.size(); p++) {
            Pote pote = potes.get(p);
            int melhor = pote.elegiveis().stream()
                    .mapToInt(j -> resultados.get(jogadores.indexOf(j)).pontuacao())
                    .max().orElseThrow();
            List<Jogador> vencedores = new ArrayList<>();
            for (int k = 1; k <= jogadores.size(); k++) {
                Jogador j = jogadores.get((dealer + k) % jogadores.size());
                if (pote.elegiveis().contains(j) && resultados.get(jogadores.indexOf(j)).pontuacao() == melhor) {
                    vencedores.add(j);
                }
            }

            int parte = pote.montante() / vencedores.size();
            int sobra = pote.montante() % vencedores.size();
            for (int k = 0; k < vencedores.size(); k++) {
                vencedores.get(k).receber(parte + (k < sobra ? 1 : 0));
            }

            String nomePote = p == 0 ? "Pote principal" : "Pote lateral " + p;
            String texto = vencedores.size() == 1 ? vencedores.get(0).getNome() + " vence" : "Dividido entre " + vencedores;
            System.out.printf("%s (%d): %s com %s%n", nomePote, pote.montante(), texto,
                    resultados.get(jogadores.indexOf(vencedores.get(0))).categoria().nome());
        }
    }

    // --- AUXILIARES ---
    private int proximoParticipante(int indice) {
        for (int k = 1; k <= jogadores.size(); k++) {
            int i = (indice + k + jogadores.size()) % jogadores.size();
            if (jogadores.get(i).isParticipando()) {
                return i;
            }
        }
        throw new IllegalStateException("Nenhum jogador participando.");
    }

    private int comFichas() {
        return (int) jogadores.stream().filter(j -> j.getFichas() > 0).count();
    }

    private int emJogo() {
        return (int) jogadores.stream().filter(Jogador::emJogo).count();
    }

    private int poteTotal() {
        return jogadores.stream().mapToInt(Jogador::getTotalApostado).sum();
    }

    private void mostrarFichas() {
        StringBuilder sb = new StringBuilder("\nFichas: ");
        for (Jogador j : jogadores) {
            sb.append(j.getNome()).append('=').append(j.getFichas()).append("  ");
        }
        System.out.println(sb.toString().stripTrailing());
    }
}

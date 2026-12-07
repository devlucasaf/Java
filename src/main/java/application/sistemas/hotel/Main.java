package application.sistemas.hotel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private final Hotel     hotel;
    private final Scanner   scanner;

    public Main(Hotel hotel, Scanner scanner) {
        this.hotel = hotel;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        Hotel hotel = criarHotelComDados();
        new Main(hotel, new Scanner(System.in)).executar();
    }

    public void executar() {
        System.out.println("========================================");
        System.out.println("   " + hotel.getNome().toUpperCase());
        System.out.println("   " + hotel.getEndereco());
        System.out.println("========================================");

        try {
            while (true) {
                exibirMenu();
                int opcao = lerInteiro("Escolha uma opção: ", 0, 14);
                if (opcao == 0) {
                    System.out.println("Até logo!");
                    return;
                }

                try {
                    executarOpcao(opcao);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Erro: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada encerrada. Saindo do sistema.");
        }
    }

    private void exibirMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println(" 1 - Listar quartos");
        System.out.println(" 2 - Listar hóspedes");
        System.out.println(" 3 - Cadastrar hóspede");
        System.out.println(" 4 - Buscar quartos disponíveis");
        System.out.println(" 5 - Fazer reserva");
        System.out.println(" 6 - Cancelar reserva");
        System.out.println(" 7 - Listar reservas");
        System.out.println(" 8 - Check-in");
        System.out.println(" 9 - Registrar consumo (frigobar/serviço de quarto)");
        System.out.println("10 - Check-out com fatura");
        System.out.println("11 - Liberar quarto após limpeza");
        System.out.println("12 - Relatório de ocupação");
        System.out.println("13 - Relatório de faturamento");
        System.out.println("14 - Listar funcionários");
        System.out.println(" 0 - Sair");
    }

    private void executarOpcao(int opcao) {
        switch (opcao) {
            case 1 -> listarQuartos();
            case 2 -> listarHospedes();
            case 3 -> cadastrarHospede();
            case 4 -> buscarDisponiveis();
            case 5 -> fazerReserva();
            case 6 -> cancelarReserva();
            case 7 -> listarReservas();
            case 8 -> fazerCheckIn();
            case 9 -> registrarConsumo();
            case 10 -> fazerCheckOut();
            case 11 -> liberarQuarto();
            case 12 -> relatorioOcupacao();
            case 13 -> hotel.exibirRelatorioFaturamento();
            case 14 -> listarFuncionarios();
            default -> System.out.println("Opção inválida.");
        }
    }

    // --- OPERAÇÕES DO MENU ---

    private void listarQuartos() {
        System.out.println("\n--- QUARTOS ---");
        hotel.getQuartos().forEach(System.out::println);
    }

    private void listarHospedes() {
        System.out.println("\n--- HÓSPEDES ---");
        hotel.getHospedes().forEach(System.out::println);
    }

    private void listarFuncionarios() {
        System.out.println("\n--- FUNCIONÁRIOS ---");
        hotel.getFuncionarios().forEach(System.out::println);
    }

    private void listarReservas() {
        System.out.println("\n--- RESERVAS ---");
        if (hotel.getReservas().isEmpty()) {
            System.out.println("Nenhuma reserva cadastrada.");
            return;
        }

        hotel.getReservas().forEach(System.out::println);
    }

    private void cadastrarHospede() {
        System.out.println("\n--- CADASTRO DE HÓSPEDE ---");
        String nome = lerTexto("Nome: ");
        String cpf = lerTexto("CPF: ");
        String telefone = lerTexto("Telefone: ");
        String email = lerTexto("E-mail: ");

        Hospede hospede = hotel.cadastrarHospede(new Hospede(nome, cpf, telefone, email));
        System.out.println("Hóspede cadastrado: " + hospede);
    }

    private void buscarDisponiveis() {
        System.out.println("\n--- BUSCA DE QUARTOS DISPONÍVEIS ---");
        LocalDate checkIn = lerData("Check-in");
        LocalDate checkOut = lerData("Check-out");
        TipoQuarto tipo = lerTipoQuarto(true);
        int pessoas = lerInteiro("Número de pessoas: ", 1, 10);

        List<Quarto> disponiveis = hotel.buscarQuartosDisponiveis(checkIn, checkOut, tipo, pessoas);
        imprimirDisponiveis(disponiveis, checkIn, checkOut);
    }

    private void fazerReserva() {
        System.out.println("\n--- NOVA RESERVA ---");
        String cpf = lerTexto("CPF do hóspede: ");
        Hospede hospede = hotel.buscarHospede(cpf)
                .orElseThrow(() -> new IllegalArgumentException("Hóspede não cadastrado. Use a opção 3 primeiro."));
        System.out.println("Hóspede: " + hospede.getNome());

        LocalDate checkIn = lerData("Check-in");
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Não é possível reservar com check-in no passado");
        }

        LocalDate checkOut = lerData("Check-out");
        TipoQuarto tipo = lerTipoQuarto(true);
        int pessoas = lerInteiro("Número de pessoas: ", 1, 10);

        List<Quarto> disponiveis = hotel.buscarQuartosDisponiveis(checkIn, checkOut, tipo, pessoas);
        if (disponiveis.isEmpty()) {
            System.out.println("Nenhum quarto disponível para os critérios informados.");
            return;
        }

        imprimirDisponiveis(disponiveis, checkIn, checkOut);
        int numero = lerInteiro("Número do quarto escolhido: ", 1, Integer.MAX_VALUE);
        if (disponiveis.stream().noneMatch(q -> q.getNumero() == numero)) {
            throw new IllegalArgumentException("O quarto " + numero + " não está na lista de disponíveis");
        }

        Reserva reserva = hotel.reservar(hospede.getCpf(), numero, checkIn, checkOut, pessoas);
        System.out.printf("Reserva realizada! %s%nValor previsto das diárias: R$ %.2f%n", reserva, reserva.valorDiarias());
    }

    private void cancelarReserva() {
        List<Reserva> confirmadas = filtrar(StatusReserva.CONFIRMADA);
        if (confirmadas.isEmpty()) {
            System.out.println("Não há reservas confirmadas para cancelar.");
            return;
        }

        System.out.println("\n--- CANCELAR RESERVA ---");
        confirmadas.forEach(System.out::println);
        int id = lerInteiro("Número da reserva: ", 1, Integer.MAX_VALUE);
        if (!lerSimNao("Confirma o cancelamento? (s/n): ")) {
            System.out.println("Cancelamento abortado.");
            return;
        }

        System.out.println("Reserva cancelada: " + hotel.cancelarReserva(id));
    }

    private void fazerCheckIn() {
        List<Reserva> confirmadas = filtrar(StatusReserva.CONFIRMADA);
        if (confirmadas.isEmpty()) {
            System.out.println("Não há reservas aguardando check-in.");
            return;
        }

        System.out.println("\n--- CHECK-IN ---");
        confirmadas.forEach(System.out::println);
        int id = lerInteiro("Número da reserva: ", 1, Integer.MAX_VALUE);
        Reserva reserva = hotel.fazerCheckIn(id, LocalDate.now());
        System.out.printf("Check-in realizado! Bem-vindo(a), %s. Quarto %d.%n",
                reserva.getHospede().getNome(), reserva.getQuarto().getNumero());
    }

    private void registrarConsumo() {
        List<Reserva> hospedagens = filtrar(StatusReserva.EM_ANDAMENTO);
        if (hospedagens.isEmpty()) {
            System.out.println("Não há hóspedes no hotel no momento.");
            return;
        }

        System.out.println("\n--- REGISTRAR CONSUMO ---");
        hospedagens.forEach(r -> System.out.printf("Quarto %d - %s%n", r.getQuarto().getNumero(), r.getHospede().getNome()));
        int numero = lerInteiro("Número do quarto: ", 1, Integer.MAX_VALUE);

        TipoConsumo[] tipos = TipoConsumo.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.printf("%d - %s%n", i + 1, tipos[i].getDescricao());
        }
        TipoConsumo tipo = tipos[lerInteiro("Tipo de consumo: ", 1, tipos.length) - 1];
        String descricao = lerTexto("Descrição do item: ");
        int quantidade = lerInteiro("Quantidade: ", 1, 100);
        double valor = lerDecimal("Valor unitário (R$): ", 0.01, 100_000);

        Consumo consumo = hotel.registrarConsumo(numero, new Consumo(tipo, descricao, quantidade, valor, LocalDateTime.now()));
        System.out.printf("Consumo registrado no quarto %d: R$ %.2f%n", numero, consumo.total());
    }

    private void fazerCheckOut() {
        List<Reserva> hospedagens = filtrar(StatusReserva.EM_ANDAMENTO);
        if (hospedagens.isEmpty()) {
            System.out.println("Não há hóspedes para check-out.");
            return;
        }

        System.out.println("\n--- CHECK-OUT ---");
        hospedagens.forEach(System.out::println);
        int id = lerInteiro("Número da reserva: ", 1, Integer.MAX_VALUE);
        Fatura previa = hotel.previaFatura(id);
        previa.imprimir();

        double total = previa.total();
        System.out.println("\nForma de pagamento:");
        System.out.println("1 - PIX");
        System.out.println("2 - Cartão de crédito");
        System.out.println("3 - Cartão de débito");
        System.out.println("4 - Dinheiro");
        Pagamento pagamento = switch (lerInteiro("Opção: ", 1, 4)) {
            case 1 -> new Pagamento.Pix(total, lerTexto("Chave PIX do hotel/pagador: "));
            case 2 -> new Pagamento.Cartao(total, lerFinalCartao(), true, lerInteiro("Parcelas (1-12): ", 1, 12));
            case 3 -> new Pagamento.Cartao(total, lerFinalCartao(), false, 1);
            default -> new Pagamento.Dinheiro(total, lerDecimal("Valor recebido (R$): ", total, 1_000_000));
        };

        Fatura fatura = hotel.fazerCheckOut(id, pagamento);
        fatura.imprimir();
        System.out.printf("Check-out concluído. Quarto %d aguardando limpeza.%n", fatura.reserva().getQuarto().getNumero());
    }

    private void liberarQuarto() {
        List<Quarto> sujos = hotel.getQuartos().stream().filter(q -> q.getStatus() == StatusQuarto.LIMPEZA).toList();
        if (sujos.isEmpty()) {
            System.out.println("Nenhum quarto aguardando limpeza.");
            return;
        }

        System.out.println("\n--- QUARTOS AGUARDANDO LIMPEZA ---");
        sujos.forEach(System.out::println);
        int numero = lerInteiro("Número do quarto: ", 1, Integer.MAX_VALUE);
        Camareira camareira = hotel.liberarQuarto(numero);
        System.out.printf("Quarto %d limpo por %s e disponível novamente.%n", numero, camareira.getNome());
    }

    private void relatorioOcupacao() {
        System.out.println("\n--- PERÍODO DO RELATÓRIO ---");
        LocalDate inicio = lerData("Data inicial");
        LocalDate fim = lerData("Data final");
        hotel.exibirRelatorioOcupacao(inicio, fim);
    }

    private void imprimirDisponiveis(List<Quarto> disponiveis, LocalDate checkIn, LocalDate checkOut) {
        System.out.printf("%nQuartos disponíveis de %s a %s:%n", checkIn.format(FORMATO), checkOut.format(FORMATO));
        if (disponiveis.isEmpty()) {
            System.out.println("  (nenhum)");
            return;
        }

        long noites = ChronoUnit.DAYS.between(checkIn, checkOut);
        for (Quarto quarto : disponiveis) {
            System.out.printf("  Quarto %d | %-12s | até %d hóspede(s) | R$ %8.2f/noite | Total %d noite(s): R$ %.2f%n",
                    quarto.getNumero(), quarto.getTipo().getDescricao(), quarto.getTipo().getCapacidade(),
                    quarto.getDiaria(), noites, noites * quarto.getDiaria());
        }
    }

    private List<Reserva> filtrar(StatusReserva status) {
        return hotel.getReservas().stream().filter(r -> r.getStatus() == status).toList();
    }

    // --- LEITURA ROBUSTA DA ENTRADA ---

    private String lerLinha(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String lerTexto(String prompt) {
        while (true) {
            String texto = lerLinha(prompt);
            if (!texto.isEmpty()) {
                return texto;
            }

            System.out.println("Valor obrigatório.");
        }
    }

    private String lerFinalCartao() {
        while (true) {
            String digitos = lerLinha("4 últimos dígitos do cartão: ");
            if (digitos.matches("\\d{4}")) {
                return digitos;
            }

            System.out.println("Informe exatamente 4 dígitos.");
        }
    }

    private int lerInteiro(String prompt, int minimo, int maximo) {
        while (true) {
            String linha = lerLinha(prompt);
            try {
                int valor = Integer.parseInt(linha);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }

                System.out.printf("Informe um número entre %d e %d.%n", minimo, maximo);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: digite um número inteiro.");
            }
        }
    }

    private double lerDecimal(String prompt, double minimo, double maximo) {
        while (true) {
            String linha = lerLinha(prompt).replace(",", ".");
            try {
                double valor = Double.parseDouble(linha);
                if (valor >= minimo - 1e-9 && valor <= maximo) {
                    return valor;
                }

                System.out.printf("Informe um valor entre %.2f e %.2f.%n", minimo, maximo);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: digite um valor numérico (ex.: 12,50).");
            }
        }
    }

    private boolean lerSimNao(String prompt) {
        while (true) {
            String linha = lerLinha(prompt).toLowerCase();
            if (linha.equals("s") || linha.equals("sim")) {
                return true;
            }

            if (linha.equals("n") || linha.equals("não") || linha.equals("nao")) {
                return false;
            }

            System.out.println("Responda com 's' ou 'n'.");
        }
    }

    // --- ACEITA dd/mm/aaaa, "hoje", "hoje+N" OU "hoje-N" ---
    private LocalDate lerData(String rotulo) {
        while (true) {
            String linha = lerLinha(rotulo + " (dd/mm/aaaa, 'hoje', 'hoje+N' ou 'hoje-N'): ").toLowerCase().replace(" ", "");
            try {
                if (linha.matches("hoje([+-]\\d{1,4})?")) {
                    int deslocamento = linha.length() > 4 ? Integer.parseInt(linha.substring(4)) : 0;
                    return LocalDate.now().plusDays(deslocamento);
                }

                return LocalDate.parse(linha, FORMATO);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida.");
            }
        }
    }

    private TipoQuarto lerTipoQuarto(boolean permitirQualquer) {
        TipoQuarto[] tipos = TipoQuarto.values();
        if (permitirQualquer) {
            System.out.println("0 - Qualquer tipo");
        }
        for (int i = 0; i < tipos.length; i++) {
            System.out.printf("%d - %s (R$ %.2f, até %d pessoa(s))%n",
                    i + 1, tipos[i].getDescricao(), tipos[i].getDiaria(), tipos[i].getCapacidade());
        }

        int opcao = lerInteiro("Tipo de quarto: ", permitirQualquer ? 0 : 1, tipos.length);
        return opcao == 0 ? null : tipos[opcao - 1];
    }

    // --- DADOS DE EXEMPLO (DATAS RELATIVAS AO DIA ATUAL) ---
    static Hotel criarHotelComDados() {
        Hotel hotel = new Hotel("Hotel Mar Azul", "Av. Beira-Mar, 1500 - Florianópolis/SC");

        hotel.adicionarQuarto(new Quarto(101, TipoQuarto.SOLTEIRO));
        hotel.adicionarQuarto(new Quarto(102, TipoQuarto.SOLTEIRO));
        hotel.adicionarQuarto(new Quarto(103, TipoQuarto.SOLTEIRO));
        hotel.adicionarQuarto(new Quarto(104, TipoQuarto.SOLTEIRO));
        hotel.adicionarQuarto(new Quarto(201, TipoQuarto.CASAL));
        hotel.adicionarQuarto(new Quarto(202, TipoQuarto.CASAL));
        hotel.adicionarQuarto(new Quarto(203, TipoQuarto.CASAL));
        hotel.adicionarQuarto(new Quarto(204, TipoQuarto.CASAL));
        hotel.adicionarQuarto(new Quarto(301, TipoQuarto.SUITE));
        hotel.adicionarQuarto(new Quarto(302, TipoQuarto.SUITE));
        hotel.adicionarQuarto(new Quarto(401, TipoQuarto.PRESIDENCIAL));
        hotel.buscarQuarto(104).ifPresent(q -> q.setStatus(StatusQuarto.MANUTENCAO));

        hotel.adicionarFuncionario(new Recepcionista("Paula Mendes", "R001", 2600.00, "Manhã"));
        hotel.adicionarFuncionario(new Recepcionista("Bruno Teixeira", "R002", 2600.00, "Noite"));
        hotel.adicionarFuncionario(new Camareira("Rosa Lima", "C001", 1900.00, 1));
        hotel.adicionarFuncionario(new Camareira("Sandra Pires", "C002", 1900.00, 2));

        hotel.cadastrarHospede(new Hospede("Lucas Freitas", "123.456.789-00", "(11) 98765-4321", "lucas@email.com"));
        hotel.cadastrarHospede(new Hospede("Mariana Costa", "987.654.321-00", "(11) 91234-5678", "mariana@email.com"));
        hotel.cadastrarHospede(new Hospede("Fernando Alves", "456.789.123-00", "(48) 95555-1234", "fernando@email.com"));
        hotel.cadastrarHospede(new Hospede("Juliana Rocha", "321.654.987-00", "(48) 97777-0000", "juliana@email.com"));

        LocalDate hoje = LocalDate.now();

        // Hospedagem já encerrada, com fatura paga
        Reserva encerrada = hotel.reservar("321.654.987-00", 202, hoje.minusDays(5), hoje.minusDays(2), 2);
        hotel.fazerCheckIn(encerrada.getId(), hoje.minusDays(5));
        hotel.registrarConsumo(202, new Consumo(TipoConsumo.SERVICO_DE_QUARTO, "Café da manhã no quarto", 2, 45.00,
                hoje.minusDays(4).atTime(8, 30)));
        hotel.fazerCheckOut(encerrada.getId(),
                new Pagamento.Pix(hotel.previaFatura(encerrada.getId()).total(), "juliana@email.com"));
        hotel.liberarQuarto(202);

        // Hospedagem em andamento
        Reserva emAndamento = hotel.reservar("123.456.789-00", 201, hoje.minusDays(2), hoje.plusDays(1), 2);
        hotel.fazerCheckIn(emAndamento.getId(), hoje.minusDays(2));
        hotel.registrarConsumo(201, new Consumo(TipoConsumo.FRIGOBAR, "Água mineral", 2, 8.00,
                hoje.minusDays(2).atTime(22, 10)));
        hotel.registrarConsumo(201, new Consumo(TipoConsumo.FRIGOBAR, "Cerveja long neck", 3, 14.00,
                hoje.minusDays(1).atTime(21, 40)));
        hotel.registrarConsumo(201, new Consumo(TipoConsumo.SERVICO_DE_QUARTO, "Jantar - risoto de camarão", 1, 98.00,
                hoje.minusDays(1).atTime(20, 15)));

        // Reservas futuras
        hotel.reservar("987.654.321-00", 301, hoje, hoje.plusDays(3), 3);
        hotel.reservar("456.789.123-00", 101, hoje.plusDays(5), hoje.plusDays(7), 1);
        hotel.reservar("987.654.321-00", 401, hoje.plusDays(10), hoje.plusDays(12), 4);

        return hotel;
    }
}

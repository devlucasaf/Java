package application.sistemas.hotel;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Hotel {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String                nome;
    private final String                endereco;
    private final List<Quarto>          quartos;
    private final List<Hospede>         hospedes;
    private final List<Reserva>         reservas;
    private final List<Funcionario>     funcionarios;
    private final List<Fatura>          faturas;

    public Hotel(String nome, String endereco) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do hotel não pode ser vazio");
        }

        this.nome = nome;
        this.endereco = endereco;
        this.quartos = new ArrayList<>();
        this.hospedes = new ArrayList<>();
        this.reservas = new ArrayList<>();
        this.funcionarios = new ArrayList<>();
        this.faturas = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public List<Quarto> getQuartos() {
        return Collections.unmodifiableList(quartos);
    }

    public List<Hospede> getHospedes() {
        return Collections.unmodifiableList(hospedes);
    }

    public List<Reserva> getReservas() {
        return Collections.unmodifiableList(reservas);
    }

    public List<Funcionario> getFuncionarios() {
        return Collections.unmodifiableList(funcionarios);
    }

    public List<Fatura> getFaturas() {
        return Collections.unmodifiableList(faturas);
    }

    // --- CADASTROS ---

    public void adicionarQuarto(Quarto quarto) {
        if (buscarQuarto(quarto.getNumero()).isPresent()) {
            throw new IllegalArgumentException("Já existe o quarto " + quarto.getNumero());
        }

        quartos.add(quarto);
        quartos.sort(Comparator.comparingInt(Quarto::getNumero));
    }

    public void adicionarFuncionario(Funcionario funcionario) {
        funcionarios.add(funcionario);
    }

    public Hospede cadastrarHospede(Hospede hospede) {
        if (buscarHospede(hospede.getCpf()).isPresent()) {
            throw new IllegalArgumentException("Já existe hóspede cadastrado com o CPF " + hospede.getCpf());
        }

        hospedes.add(hospede);
        return hospede;
    }

    public Optional<Hospede> buscarHospede(String cpf) {
        String chave = normalizarCpf(cpf);
        return hospedes.stream().filter(h -> normalizarCpf(h.getCpf()).equals(chave)).findFirst();
    }

    public Optional<Quarto> buscarQuarto(int numero) {
        return quartos.stream().filter(q -> q.getNumero() == numero).findFirst();
    }

    public Optional<Reserva> buscarReserva(int id) {
        return reservas.stream().filter(r -> r.getId() == id).findFirst();
    }

    public List<Reserva> reservasAtivas() {
        return reservas.stream().filter(Reserva::isAtiva).toList();
    }

    public boolean isDisponivel(Quarto quarto, LocalDate checkIn, LocalDate checkOut) {
        if (quarto.getStatus() == StatusQuarto.MANUTENCAO) {
            return false;
        }

        return reservas.stream()
                .filter(r -> r.getQuarto() == quarto && r.isAtiva())
                .noneMatch(r -> r.sobrepoe(checkIn, checkOut));
    }

    public List<Quarto> buscarQuartosDisponiveis(LocalDate checkIn, LocalDate checkOut, TipoQuarto tipo, int pessoas) {
        validarPeriodo(checkIn, checkOut);
        return quartos.stream()
                .filter(q -> tipo == null || q.getTipo() == tipo)
                .filter(q -> q.getTipo().getCapacidade() >= pessoas)
                .filter(q -> isDisponivel(q, checkIn, checkOut))
                .toList();
    }

    public Reserva reservar(String cpf, int numeroQuarto, LocalDate checkIn, LocalDate checkOut, int pessoas) {
        validarPeriodo(checkIn, checkOut);
        Hospede hospede = buscarHospede(cpf)
                .orElseThrow(() -> new IllegalArgumentException("Hóspede não encontrado: " + cpf));
        Quarto quarto = buscarQuarto(numeroQuarto)
                .orElseThrow(() -> new IllegalArgumentException("Quarto inexistente: " + numeroQuarto));

        if (!isDisponivel(quarto, checkIn, checkOut)) {
            throw new IllegalStateException(String.format("O quarto %d não está disponível de %s a %s",
                    numeroQuarto, checkIn.format(FORMATO), checkOut.format(FORMATO)));
        }

        Reserva reserva = new Reserva(hospede, quarto, checkIn, checkOut, pessoas);
        reservas.add(reserva);
        return reserva;
    }

    public Reserva cancelarReserva(int id) {
        Reserva reserva = obterReserva(id);
        reserva.cancelar();
        return reserva;
    }

    public Reserva fazerCheckIn(int idReserva, LocalDate hoje) {
        Reserva reserva = obterReserva(idReserva);
        Quarto quarto = reserva.getQuarto();

        if (hoje.isBefore(reserva.getCheckIn()) || !hoje.isBefore(reserva.getCheckOut())) {
            throw new IllegalStateException(String.format("Check-in permitido apenas entre %s e %s",
                    reserva.getCheckIn().format(FORMATO), reserva.getCheckOut().minusDays(1).format(FORMATO)));
        }

        if (quarto.getStatus() != StatusQuarto.DISPONIVEL) {
            throw new IllegalStateException("O quarto " + quarto.getNumero() + " está: "
                    + quarto.getStatus().getDescricao());
        }

        reserva.iniciarHospedagem();
        quarto.setStatus(StatusQuarto.OCUPADO);
        recepcionistaDaVez().registrarCheckIn();
        return reserva;
    }

    public Consumo registrarConsumo(int numeroQuarto, Consumo consumo) {
        Reserva reserva = hospedagemNoQuarto(numeroQuarto)
                .orElseThrow(() -> new IllegalStateException("Não há hóspede no quarto " + numeroQuarto));
        reserva.adicionarConsumo(consumo);
        return consumo;
    }

    public Optional<Reserva> hospedagemNoQuarto(int numeroQuarto) {
        return reservas.stream()
                .filter(r -> r.getStatus() == StatusReserva.EM_ANDAMENTO && r.getQuarto().getNumero() == numeroQuarto)
                .findFirst();
    }

    public Fatura previaFatura(int idReserva) {
        Reserva reserva = obterReserva(idReserva);
        if (reserva.getStatus() != StatusReserva.EM_ANDAMENTO) {
            throw new IllegalStateException("A reserva #" + idReserva + " não está em andamento");
        }

        return Fatura.previa(reserva);
    }

    public Fatura fazerCheckOut(int idReserva, Pagamento pagamento) {
        Fatura previa = previaFatura(idReserva);
        if (pagamento == null) {
            throw new IllegalArgumentException("O pagamento é obrigatório");
        }

        if (Math.abs(pagamento.valor() - previa.total()) > 0.005) {
            throw new IllegalArgumentException(String.format(
                    "Valor do pagamento (R$ %.2f) difere do total da fatura (R$ %.2f)", pagamento.valor(), previa.total()));
        }

        Reserva reserva = previa.reserva();
        reserva.finalizar();
        reserva.getQuarto().setStatus(StatusQuarto.LIMPEZA);
        recepcionistaDaVez().registrarCheckOut();

        Fatura fatura = previa.comPagamento(pagamento);
        faturas.add(fatura);
        return fatura;
    }

    public Camareira liberarQuarto(int numeroQuarto) {
        Quarto quarto = buscarQuarto(numeroQuarto)
                .orElseThrow(() -> new IllegalArgumentException("Quarto inexistente: " + numeroQuarto));
        Camareira camareira = funcionarios.stream()
                .filter(f -> f instanceof Camareira)
                .map(f -> (Camareira) f)
                .min(Comparator.comparingInt((Camareira c) -> c.getAndarResponsavel() == quarto.getAndar() ? 0 : 1)
                        .thenComparingInt(Camareira::getQuartosLimpos))
                .orElseThrow(() -> new IllegalStateException("Nenhuma camareira cadastrada"));
        camareira.limpar(quarto);
        return camareira;
    }

    // --- DISTRIBUI OS ATENDIMENTOS ENTRE OS RECEPCIONISTAS (QUEM ATENDEU MENOS ATENDE AGORA) ---
    private Recepcionista recepcionistaDaVez() {
        return funcionarios.stream()
                .filter(f -> f instanceof Recepcionista)
                .map(f -> (Recepcionista) f)
                .min(Comparator.comparingInt(Recepcionista::getAtendimentos))
                .orElseThrow(() -> new IllegalStateException("Nenhum recepcionista cadastrado"));
    }

    // --- RELATÓRIOS ---

    public void exibirRelatorioOcupacao(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        long dias = ChronoUnit.DAYS.between(inicio, fim);

        System.out.println("\n========================================");
        System.out.println("   RELATÓRIO DE OCUPAÇÃO");
        System.out.println("========================================");

        Map<StatusQuarto, Long> porStatus = new EnumMap<>(StatusQuarto.class);
        for (StatusQuarto status : StatusQuarto.values()) {
            porStatus.put(status, quartos.stream().filter(q -> q.getStatus() == status).count());
        }

        System.out.println("Situação atual dos quartos:");
        porStatus.forEach((status, qtd) -> System.out.printf("  %-20s %3d%n", status.getDescricao() + ":", qtd));

        System.out.printf("%nPeríodo: %s a %s (%d noite(s))%n", inicio.format(FORMATO), fim.format(FORMATO), dias);
        System.out.printf("%-14s %8s %16s %10s%n", "Tipo", "Quartos", "Noites ocupadas", "Ocupação");

        long totalOcupadas = 0;
        for (TipoQuarto tipo : TipoQuarto.values()) {
            long quantidade = quartos.stream().filter(q -> q.getTipo() == tipo).count();
            long ocupadas = noitesOcupadas(inicio, fim, tipo);
            totalOcupadas += ocupadas;
            double taxa = quantidade == 0 ? 0 : 100.0 * ocupadas / (quantidade * dias);
            System.out.printf("%-14s %8d %16d %9.1f%%%n", tipo.getDescricao(), quantidade, ocupadas, taxa);
        }

        long capacidade = quartos.size() * dias;
        System.out.printf("%-14s %8d %16d %9.1f%%%n", "TOTAL", quartos.size(), totalOcupadas,
                capacidade == 0 ? 0 : 100.0 * totalOcupadas / capacidade);

        System.out.println("\nHóspedes atualmente no hotel:");
        List<Reserva> emAndamento = reservas.stream().filter(r -> r.getStatus() == StatusReserva.EM_ANDAMENTO).toList();
        if (emAndamento.isEmpty()) {
            System.out.println("  (nenhum)");
        }
        emAndamento.forEach(r -> System.out.println("  " + r));
    }

    public void exibirRelatorioFaturamento() {
        System.out.println("\n========================================");
        System.out.println("   RELATÓRIO DE FATURAMENTO");
        System.out.println("========================================");

        if (faturas.isEmpty()) {
            System.out.println("Nenhuma fatura emitida até o momento.");
        } else {
            double diarias = faturas.stream().mapToDouble(Fatura::diarias).sum();
            double consumos = faturas.stream().mapToDouble(Fatura::consumos).sum();
            double taxas = faturas.stream().mapToDouble(Fatura::taxaServico).sum();
            double total = faturas.stream().mapToDouble(Fatura::total).sum();

            System.out.printf("Faturas emitidas: %d%n", faturas.size());
            System.out.printf("%-24s R$ %10.2f%n", "Diárias:", diarias);
            System.out.printf("%-24s R$ %10.2f%n", "Consumos:", consumos);
            System.out.printf("%-24s R$ %10.2f%n", "Taxas de serviço:", taxas);
            System.out.printf("%-24s R$ %10.2f%n", "TOTAL FATURADO:", total);
            System.out.printf("%-24s R$ %10.2f%n", "Ticket médio:", total / faturas.size());

            System.out.println("\nPor forma de pagamento:");
            Map<String, Double> porForma = new LinkedHashMap<>();
            faturas.forEach(f -> porForma.merge(f.pagamento().forma(), f.total(), Double::sum));
            porForma.forEach((forma, valor) -> System.out.printf("  %-22s R$ %10.2f%n", forma, valor));

            System.out.println("\nPor tipo de quarto:");
            Map<TipoQuarto, Double> porTipo = new EnumMap<>(TipoQuarto.class);
            faturas.forEach(f -> porTipo.merge(f.reserva().getQuarto().getTipo(), f.total(), Double::sum));
            porTipo.forEach((tipo, valor) -> System.out.printf("  %-22s R$ %10.2f%n", tipo.getDescricao(), valor));
        }

        double emAberto = reservas.stream()
                .filter(r -> r.getStatus() == StatusReserva.EM_ANDAMENTO)
                .mapToDouble(r -> Fatura.previa(r).total())
                .sum();
        double previsto = reservas.stream()
                .filter(r -> r.getStatus() == StatusReserva.CONFIRMADA)
                .mapToDouble(Reserva::valorDiarias)
                .sum();
        System.out.printf("%nEm aberto (hospedagens em andamento): R$ %.2f%n", emAberto);
        System.out.printf("Previsto em diárias (reservas confirmadas): R$ %.2f%n", previsto);
    }

    private long noitesOcupadas(LocalDate inicio, LocalDate fim, TipoQuarto tipo) {
        return reservas.stream()
                .filter(r -> r.getStatus() != StatusReserva.CANCELADA)
                .filter(r -> r.getQuarto().getTipo() == tipo)
                .mapToLong(r -> r.noitesNoPeriodo(inicio, fim))
                .sum();
    }

    private Reserva obterReserva(int id) {
        return buscarReserva(id).orElseThrow(() -> new IllegalArgumentException("Reserva não encontrada: #" + id));
    }

    private static void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || !fim.isAfter(inicio)) {
            throw new IllegalArgumentException("Período inválido: a data final deve ser posterior à inicial");
        }
    }

    private static String normalizarCpf(String cpf) {
        return cpf == null ? "" : cpf.replaceAll("\\D", "");
    }
}

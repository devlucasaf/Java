package application.sistemas.hotel;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Reserva {
    private static int sequencia = 1;

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final int           id;
    private final Hospede       hospede;
    private final Quarto        quarto;
    private final LocalDate     checkIn;
    private final LocalDate     checkOut;
    private final int           numeroHospedes;
    private final List<Consumo> consumos;
    private StatusReserva       status;

    public Reserva(Hospede hospede, Quarto quarto, LocalDate checkIn, LocalDate checkOut, int numeroHospedes) {
        if (hospede == null) {
            throw new IllegalArgumentException("O hóspede não pode ser nulo");
        }

        if (quarto == null) {
            throw new IllegalArgumentException("O quarto não pode ser nulo");
        }

        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("As datas de check-in e check-out são obrigatórias");
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("O check-out deve ser posterior ao check-in");
        }

        if (numeroHospedes <= 0 || numeroHospedes > quarto.getTipo().getCapacidade()) {
            throw new IllegalArgumentException(String.format(
                    "Número de hóspedes inválido: o quarto %s comporta até %d pessoa(s)",
                    quarto.getTipo().getDescricao(), quarto.getTipo().getCapacidade()));
        }

        this.id = sequencia++;
        this.hospede = hospede;
        this.quarto = quarto;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.numeroHospedes = numeroHospedes;
        this.consumos = new ArrayList<>();
        this.status = StatusReserva.CONFIRMADA;
    }

    public int getId() {
        return id;
    }

    public Hospede getHospede() {
        return hospede;
    }

    public Quarto getQuarto() {
        return quarto;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public int getNumeroHospedes() {
        return numeroHospedes;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public List<Consumo> getConsumos() {
        return Collections.unmodifiableList(consumos);
    }

    public boolean isAtiva() {
        return status == StatusReserva.CONFIRMADA || status == StatusReserva.EM_ANDAMENTO;
    }

    public long getNoites() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    // --- DOIS PERÍODOS SE SOBREPÕEM SE UM COMEÇA ANTES DO OUTRO TERMINAR (CHECK-OUT LIBERA O DIA) ---
    public boolean sobrepoe(LocalDate inicio, LocalDate fim) {
        return checkIn.isBefore(fim) && inicio.isBefore(checkOut);
    }

    // --- NOITES DESTA RESERVA DENTRO DO PERÍODO INFORMADO ---
    public long noitesNoPeriodo(LocalDate inicio, LocalDate fim) {
        LocalDate de = checkIn.isAfter(inicio) ? checkIn : inicio;
        LocalDate ate = checkOut.isBefore(fim) ? checkOut : fim;
        return Math.max(0, ChronoUnit.DAYS.between(de, ate));
    }

    public double valorDiarias() {
        return getNoites() * quarto.getDiaria();
    }

    public double totalConsumos() {
        return consumos.stream().mapToDouble(Consumo::total).sum();
    }

    public void adicionarConsumo(Consumo consumo) {
        if (status != StatusReserva.EM_ANDAMENTO) {
            throw new IllegalStateException("Só é possível lançar consumo para hóspedes com check-in realizado");
        }

        consumos.add(consumo);
    }

    void iniciarHospedagem() {
        if (status != StatusReserva.CONFIRMADA) {
            throw new IllegalStateException("Check-in só é permitido para reservas confirmadas (atual: "
                    + status.getDescricao() + ")");
        }

        status = StatusReserva.EM_ANDAMENTO;
    }

    void finalizar() {
        if (status != StatusReserva.EM_ANDAMENTO) {
            throw new IllegalStateException("Check-out só é permitido para hospedagens em andamento");
        }

        status = StatusReserva.FINALIZADA;
    }

    void cancelar() {
        if (status != StatusReserva.CONFIRMADA) {
            throw new IllegalStateException("Só é possível cancelar reservas confirmadas (atual: "
                    + status.getDescricao() + ")");
        }

        status = StatusReserva.CANCELADA;
    }

    @Override
    public String toString() {
        return String.format("Reserva #%d | %-18s | Quarto %d (%s) | %s a %s | %d noite(s) | %d hósp. | %s",
                id, hospede.getNome(), quarto.getNumero(), quarto.getTipo().getDescricao(),
                checkIn.format(FORMATO), checkOut.format(FORMATO), getNoites(), numeroHospedes,
                status.getDescricao());
    }
}

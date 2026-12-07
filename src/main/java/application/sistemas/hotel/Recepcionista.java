package application.sistemas.hotel;

public final class Recepcionista extends Funcionario {

    private final String    turno;
    private int             checkIns;
    private int             checkOuts;

    public Recepcionista(String nome, String matricula, double salario, String turno) {
        super(nome, matricula, salario);
        this.turno = turno;
    }

    public String getTurno() {
        return turno;
    }

    public int getAtendimentos() {
        return checkIns + checkOuts;
    }

    void registrarCheckIn() {
        checkIns++;
    }

    void registrarCheckOut() {
        checkOuts++;
    }

    @Override
    public String getCargo() {
        return "Recepcionista";
    }

    @Override
    public String resumoAtividades() {
        return String.format("Turno: %s | Check-ins: %d | Check-outs: %d", turno, checkIns, checkOuts);
    }
}

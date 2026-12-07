package application.sistemas.hotel;

public final class Camareira extends Funcionario {

    private final int   andarResponsavel;
    private int         quartosLimpos;

    public Camareira(String nome, String matricula, double salario, int andarResponsavel) {
        super(nome, matricula, salario);
        this.andarResponsavel = andarResponsavel;
    }

    public int getAndarResponsavel() {
        return andarResponsavel;
    }

    public int getQuartosLimpos() {
        return quartosLimpos;
    }

    void limpar(Quarto quarto) {
        if (quarto.getStatus() != StatusQuarto.LIMPEZA) {
            throw new IllegalStateException("O quarto " + quarto.getNumero() + " não está aguardando limpeza");
        }

        quarto.setStatus(StatusQuarto.DISPONIVEL);
        quartosLimpos++;
    }

    @Override
    public String getCargo() {
        return "Camareira";
    }

    @Override
    public String resumoAtividades() {
        return String.format("Andar preferencial: %dº | Quartos limpos: %d", andarResponsavel, quartosLimpos);
    }
}

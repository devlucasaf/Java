package application.sistemas.hotel;

public abstract sealed class Funcionario permits Recepcionista, Camareira {

    private final String    matricula;
    private final String    nome;
    private final double    salario;

    protected Funcionario(String nome, String matricula, double salario) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser vazio");
        }

        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("A matrícula não pode ser vazia");
        }

        if (salario < 0) {
            throw new IllegalArgumentException("O salário não pode ser negativo");
        }

        this.nome = nome;
        this.matricula = matricula;
        this.salario = salario;
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public double getSalario() {
        return salario;
    }

    public abstract String getCargo();

    public abstract String resumoAtividades();

    @Override
    public String toString() {
        return String.format("[%s] %-16s | %-13s | Salário: R$ %8.2f | %s",
                matricula, nome, getCargo(), salario, resumoAtividades());
    }
}

package application.sistemas.hotel;

public class Hospede {

    private final String    cpf;
    private String          nome;
    private String          telefone;
    private String          email;

    public Hospede(String nome, String cpf, String telefone, String email) {
        if (cpf == null || cpf.replaceAll("\\D", "").length() != 11) {
            throw new IllegalArgumentException("CPF inválido: informe 11 dígitos");
        }

        this.cpf = cpf.trim();
        setNome(nome);
        setTelefone(telefone);
        setEmail(email);
    }

    public String getCpf() {
        return cpf;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser vazio");
        }

        this.nome = nome.trim();
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("O telefone não pode ser vazio");
        }

        this.telefone = telefone.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido");
        }

        this.email = email.trim();
    }

    @Override
    public String toString() {
        return String.format("%-20s | CPF: %s | Tel: %s | %s", nome, cpf, telefone, email);
    }
}

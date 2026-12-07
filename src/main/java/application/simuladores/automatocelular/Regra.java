package application.simuladores.automatocelular;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public record Regra(String nome, Set<Integer> nascimento, Set<Integer> sobrevivencia) {

    public static final Regra CONWAY      = parse("Conway", "B3/S23");
    public static final Regra HIGHLIFE    = parse("HighLife", "B36/S23");
    public static final Regra DIA_E_NOITE = parse("Dia e Noite", "B3678/S34678");
    public static final Regra SEMENTES    = parse("Sementes", "B2/S");

    public static final List<Regra> PREDEFINIDAS = List.of(CONWAY, HIGHLIFE, DIA_E_NOITE, SEMENTES);

    public Regra {
        nascimento = Set.copyOf(nascimento);
        sobrevivencia = Set.copyOf(sobrevivencia);
    }

    public static Regra parse(String nome, String notacao) {
        if (notacao == null) {
            throw new IllegalArgumentException("A notação da regra não pode ser nula");
        }

        String[] partes = notacao.trim().toUpperCase().split("/");
        if (partes.length != 2 || !partes[0].startsWith("B") || !partes[1].startsWith("S")) {
            throw new IllegalArgumentException("Regra inválida (use o formato B3/S23): " + notacao);
        }

        return new Regra(nome, digitos(partes[0].substring(1), notacao), digitos(partes[1].substring(1), notacao));
    }

    public boolean proximoEstado(boolean viva, int vizinhos) {
        return viva ? sobrevivencia.contains(vizinhos) : nascimento.contains(vizinhos);
    }

    public String notacao() {
        StringBuilder sb = new StringBuilder("B");
        new TreeSet<>(nascimento).forEach(sb::append);
        sb.append("/S");
        new TreeSet<>(sobrevivencia).forEach(sb::append);
        return sb.toString();
    }

    public Regra proxima() {
        int indice = PREDEFINIDAS.indexOf(this);
        return PREDEFINIDAS.get((indice + 1) % PREDEFINIDAS.size());
    }

    private static Set<Integer> digitos(String texto, String notacao) {
        Set<Integer> conjunto = new TreeSet<>();
        for (char c : texto.toCharArray()) {
            if (c < '0' || c > '8') {
                throw new IllegalArgumentException("Regra inválida (vizinhos devem ser de 0 a 8): " + notacao);
            }

            conjunto.add(c - '0');
        }
        return conjunto;
    }

    @Override
    public String toString() {
        return nome + " (" + notacao() + ")";
    }
}

package application.simuladores.escalonador;

/**
 * Intervalo contínuo de execução da CPU. Um id nulo representa CPU ociosa.
 */
public record FatiaGantt(String id, int inicio, int fim) {

    public boolean ociosa() {
        return id == null;
    }

    public int tamanho() {
        return fim - inicio;
    }

    public String rotulo() {
        return ociosa() ? "--" : id;
    }
}

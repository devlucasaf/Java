package application.simuladores.escalonador;

public record ResultadoProcesso(Processo processo, int primeiraExecucao, int termino) {

    public int retorno() {
        return termino - processo.chegada();
    }

    public int espera() {
        return retorno() - processo.duracao();
    }

    public int resposta() {
        return primeiraExecucao - processo.chegada();
    }
}

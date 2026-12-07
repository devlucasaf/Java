package application.utils.jsonparser;

public class JsonException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final int linha;
    private final int coluna;

    public JsonException(String mensagem, int linha, int coluna) {
        super(mensagem + " (linha " + linha + ", coluna " + coluna + ")");
        this.linha = linha;
        this.coluna = coluna;
    }

    public JsonException(String mensagem) {
        super(mensagem);
        this.linha = -1;
        this.coluna = -1;
    }

    public int linha() {
        return linha;
    }

    public int coluna() {
        return coluna;
    }
}

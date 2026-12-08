package application.estruturas.skiplist;

public final class No<T> {
    public final T       valor;
    public final No<T>[] proximos;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public No(T valor, int niveis) {
        this.valor = valor;
        this.proximos = (No<T>[]) new No[niveis];
    }
}

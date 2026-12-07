package application.estruturas.heap;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

public class HeapBinario<T> {
    private final List<T>               dados;
    private final Comparator<? super T> comparador;

    @SuppressWarnings("unchecked")
    public HeapBinario() {
        this((a, b) -> ((Comparable<? super T>) a).compareTo(b));
    }

    public HeapBinario(Comparator<? super T> comparador) {
        if (comparador == null) {
            throw new IllegalArgumentException("Comparador não pode ser nulo");
        }

        this.dados = new ArrayList<>();
        this.comparador = comparador;
    }

    public static <T extends Comparable<? super T>> HeapBinario<T> construir(Collection<? extends T> elementos) {
        return construir(elementos, Comparator.naturalOrder());
    }

    public static <T> HeapBinario<T> construir(Collection<? extends T> elementos, Comparator<? super T> comparador) {
        HeapBinario<T> heap = new HeapBinario<>(comparador);
        heap.dados.addAll(elementos);
        for (int i = heap.dados.size() / 2 - 1; i >= 0; i--) {
            heap.descer(i);
        }
        return heap;
    }

    public void inserir(T valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Valor não pode ser nulo");
        }

        dados.add(valor);
        subir(dados.size() - 1);
    }

    public T topo() {
        if (estaVazio()) {
            throw new NoSuchElementException("Heap vazio");
        }

        return dados.get(0);
    }

    public T removerTopo() {
        if (estaVazio()) {
            throw new NoSuchElementException("Heap vazio");
        }

        T topo = dados.get(0);
        T ultimo = dados.remove(dados.size() - 1);
        if (!dados.isEmpty()) {
            dados.set(0, ultimo);
            descer(0);
        }
        return topo;
    }

    public int tamanho() {
        return dados.size();
    }

    public boolean estaVazio() {
        return dados.isEmpty();
    }

    public boolean verificar() {
        for (int i = 1; i < dados.size(); i++) {
            if (comparador.compare(dados.get((i - 1) / 2), dados.get(i)) > 0) {
                return false;
            }
        }
        return true;
    }

    public void imprimir() {
        if (estaVazio()) {
            System.out.println("(heap vazio)");
            return;
        }

        int inicio = 0;
        int largura = 1;
        int nivel = 0;
        while (inicio < dados.size()) {
            int fim = Math.min(inicio + largura, dados.size());
            System.out.println("Nível " + nivel + ": " + dados.subList(inicio, fim));
            inicio = fim;
            largura *= 2;
            nivel++;
        }
    }

    // --- ORDENACAO ---

    public static <T extends Comparable<? super T>> void heapsort(List<T> lista) {
        heapsort(lista, Comparator.naturalOrder());
    }

    public static <T> void heapsort(List<T> lista, Comparator<? super T> comparador) {
        // max-heap in-place: o maior vai para o fim a cada passo
        Comparator<? super T> inverso = comparador.reversed();
        int n = lista.size();
        for (int i = n / 2 - 1; i >= 0; i--) {
            descer(lista, i, n, inverso);
        }
        for (int fim = n - 1; fim > 0; fim--) {
            trocar(lista, 0, fim);
            descer(lista, 0, fim, inverso);
        }
    }

    private void subir(int i) {
        while (i > 0) {
            int pai = (i - 1) / 2;
            if (comparador.compare(dados.get(i), dados.get(pai)) >= 0) {
                return;
            }

            trocar(dados, i, pai);
            i = pai;
        }
    }

    private void descer(int i) {
        descer(dados, i, dados.size(), comparador);
    }

    private static <T> void descer(List<T> lista, int i, int n, Comparator<? super T> cmp) {
        while (true) {
            int esq = 2 * i + 1;
            int dir = esq + 1;
            int menor = i;
            if (esq < n && cmp.compare(lista.get(esq), lista.get(menor)) < 0) {
                menor = esq;
            }
            if (dir < n && cmp.compare(lista.get(dir), lista.get(menor)) < 0) {
                menor = dir;
            }
            if (menor == i) {
                return;
            }

            trocar(lista, i, menor);
            i = menor;
        }
    }

    private static <T> void trocar(List<T> lista, int a, int b) {
        T tmp = lista.get(a);
        lista.set(a, lista.get(b));
        lista.set(b, tmp);
    }
}

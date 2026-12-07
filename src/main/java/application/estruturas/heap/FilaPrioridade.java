package application.estruturas.heap;

import java.util.Comparator;

public class FilaPrioridade {

    public record Tarefa(String nome, int prioridade, long ordem) {
    }

    private final HeapBinario<Tarefa> heap;
    private long                      contador;

    public FilaPrioridade() {
        // maior prioridade primeiro; empate resolvido pela ordem de chegada (FIFO)
        this.heap = new HeapBinario<>(Comparator.comparingInt(Tarefa::prioridade).reversed()
                .thenComparingLong(Tarefa::ordem));
    }

    public void adicionar(String nome, int prioridade) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da tarefa não pode ser vazio");
        }

        heap.inserir(new Tarefa(nome, prioridade, contador++));
    }

    public Tarefa proxima() {
        return heap.removerTopo();
    }

    public Tarefa espiar() {
        return heap.topo();
    }

    public int tamanho() {
        return heap.tamanho();
    }

    public boolean estaVazia() {
        return heap.estaVazio();
    }
}

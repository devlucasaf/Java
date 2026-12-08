package application.estruturas.heap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== Min-heap inserindo valores ===");
        HeapBinario<Integer> minimo = new HeapBinario<>();
        for (int v : new int[] {42, 7, 19, 3, 25, 11, 1, 30, 8}) {
            minimo.inserir(v);
        }
        minimo.imprimir();
        System.out.println("Topo: " + minimo.topo() + " | tamanho: " + minimo.tamanho() + " | válido: " + minimo.verificar());

        StringBuilder sb = new StringBuilder();
        while (!minimo.estaVazio()) {
            sb.append(minimo.removerTopo()).append(' ');
        }
        System.out.println("Removendo em ordem: " + sb.toString().trim());

        System.out.println("\n=== Max-heap construído com heapify O(n) ===");
        List<String> palavras = Arrays.asList("pera", "uva", "maçã", "banana", "kiwi", "abacaxi", "laranja");
        HeapBinario<String> maximo = HeapBinario.construir(palavras, Comparator.reverseOrder());
        maximo.imprimir();
        System.out.println("Topo: " + maximo.topo() + " | válido: " + maximo.verificar());

        System.out.println("\n=== Fila de prioridade de tarefas ===");
        FilaPrioridade fila = new FilaPrioridade();
        fila.adicionar("Responder e-mails", 1);
        fila.adicionar("Corrigir bug em produção", 10);
        fila.adicionar("Revisar pull request", 5);
        fila.adicionar("Reunião de planejamento", 5);
        fila.adicionar("Atualizar documentação", 2);
        while (!fila.estaVazia()) {
            Tarefa tarefa = fila.proxima();
            System.out.printf("[prioridade %2d] %s%n", tarefa.prioridade(), tarefa.nome());
        }

        System.out.println("\n=== Heapsort de 100.000 números aleatórios ===");
        Random rnd = new Random(42);
        List<Integer> numeros = new ArrayList<>();
        for (int i = 0; i < 100_000; i++) {
            numeros.add(rnd.nextInt(1_000_000));
        }
        List<Integer> esperado = new ArrayList<>(numeros);
        esperado.sort(null);

        long inicio = System.nanoTime();
        HeapBinario.heapsort(numeros);
        long ms = (System.nanoTime() - inicio) / 1_000_000;

        boolean ordenado = true;
        for (int i = 1; i < numeros.size(); i++) {
            if (numeros.get(i - 1) > numeros.get(i)) {
                ordenado = false;
                break;
            }
        }
        System.out.println("Tempo: " + ms + " ms | ordenado: " + ordenado + " | igual a List.sort: " + numeros.equals(esperado));
        System.out.println("Menor: " + numeros.get(0) + " | maior: " + numeros.get(numeros.size() - 1));

        System.out.println("\n=== Tratamento de erros ===");
        try {
            new HeapBinario<Integer>().removerTopo();
        } catch (Exception e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}

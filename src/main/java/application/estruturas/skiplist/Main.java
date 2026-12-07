package application.estruturas.skiplist;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== Skip list (semente 3) inserindo valores ===");
        SkipList<Integer> lista = new SkipList<>(3);
        for (int v : new int[] {30, 10, 50, 20, 70, 40, 60, 5, 25, 45}) {
            lista.inserir(v);
        }
        lista.imprimir();
        System.out.println("Tamanho: " + lista.tamanho() + " | menor: " + lista.menor() + " | maior: " + lista.maior());
        System.out.println("Contem 40? " + lista.contem(40) + " | Contem 41? " + lista.contem(41));
        System.out.println("Inserir 40 de novo: " + lista.inserir(40));
        System.out.println("Intervalo [15, 50]: " + lista.intervalo(15, 50));

        System.out.println("\n=== Removendo 30, 5 e 99 ===");
        System.out.println("remover(30): " + lista.remover(30) + " | remover(5): " + lista.remover(5) + " | remover(99): " + lista.remover(99));
        lista.imprimir();

        StringBuilder sb = new StringBuilder();
        for (int v : lista) {
            sb.append(v).append(' ');
        }
        System.out.println("Iterando: " + sb.toString().trim());

        System.out.println("\n=== Comparação com TreeSet (200.000 operações aleatórias) ===");
        comparar(200_000);
    }

    private static void comparar(int operacoes) {
        Random rnd = new Random(2026);
        int[] tipos = new int[operacoes];
        int[] valores = new int[operacoes];
        for (int i = 0; i < operacoes; i++) {
            tipos[i] = rnd.nextInt(10);
            valores[i] = rnd.nextInt(100_000);
        }

        SkipList<Integer> skip = new SkipList<>(99);
        List<Boolean> resultadosSkip = new ArrayList<>(operacoes);
        long inicio = System.nanoTime();
        for (int i = 0; i < operacoes; i++) {
            int t = tipos[i];
            int v = valores[i];
            if (t < 5) {
                resultadosSkip.add(skip.inserir(v));
            } else if (t < 7) {
                resultadosSkip.add(skip.remover(v));
            } else {
                resultadosSkip.add(skip.contem(v));
            }
        }
        long msSkip = (System.nanoTime() - inicio) / 1_000_000;

        TreeSet<Integer> arvore = new TreeSet<>();
        List<Boolean> resultadosArvore = new ArrayList<>(operacoes);
        inicio = System.nanoTime();
        for (int i = 0; i < operacoes; i++) {
            int t = tipos[i];
            int v = valores[i];
            if (t < 5) {
                resultadosArvore.add(arvore.add(v));
            } else if (t < 7) {
                resultadosArvore.add(arvore.remove(v));
            } else {
                resultadosArvore.add(arvore.contains(v));
            }
        }
        long msArvore = (System.nanoTime() - inicio) / 1_000_000;

        List<Integer> conteudoSkip = new ArrayList<>();
        skip.forEach(conteudoSkip::add);
        boolean mesmosResultados = resultadosSkip.equals(resultadosArvore);
        boolean mesmoConteudo = conteudoSkip.equals(new ArrayList<>(arvore));
        boolean mesmoIntervalo = skip.intervalo(1_000, 2_000).equals(new ArrayList<>(arvore.subSet(1_000, true, 2_000, true)));

        System.out.println("SkipList: " + msSkip + " ms | TreeSet: " + msArvore + " ms");
        System.out.println("Tamanho final: " + skip.tamanho() + " vs " + arvore.size());
        System.out.println("Menor/maior: " + skip.menor() + "/" + skip.maior() + " vs " + arvore.first() + "/" + arvore.last());
        System.out.println("Resultados idênticos: " + mesmosResultados + " | conteúdo idêntico: " + mesmoConteudo
                + " | intervalo idêntico: " + mesmoIntervalo);
    }
}

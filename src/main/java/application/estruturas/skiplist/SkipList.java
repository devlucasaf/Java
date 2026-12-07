package application.estruturas.skiplist;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

public class SkipList<T extends Comparable<T>> implements Iterable<T> {
    public static final int    NIVEL_MAXIMO  = 16;
    public static final double PROBABILIDADE = 0.5;

    private final No<T>  cabeca;
    private final Random aleatorio;
    private int          nivel;
    private int          tamanho;

    private static final class No<T> {
        final T       valor;
        final No<T>[] proximos;

        @SuppressWarnings({"unchecked", "rawtypes"})
        No(T valor, int niveis) {
            this.valor = valor;
            this.proximos = (No<T>[]) new No[niveis];
        }
    }

    public SkipList() {
        this(new Random());
    }

    public SkipList(long semente) {
        this(new Random(semente));
    }

    private SkipList(Random aleatorio) {
        this.aleatorio = aleatorio;
        this.cabeca = new No<>(null, NIVEL_MAXIMO);
        this.nivel = 1;
    }

    public int tamanho() {
        return tamanho;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public boolean contem(T valor) {
        if (valor == null) {
            return false;
        }

        No<T> n = predecessor(valor, null).proximos[0];
        return n != null && n.valor.compareTo(valor) == 0;
    }

    public boolean inserir(T valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Valor não pode ser nulo");
        }

        No<T>[] atualizar = novoVetor();
        No<T> n = predecessor(valor, atualizar).proximos[0];
        if (n != null && n.valor.compareTo(valor) == 0) {
            return false;
        }

        int novoNivel = sortearNivel();
        if (novoNivel > nivel) {
            for (int i = nivel; i < novoNivel; i++) {
                atualizar[i] = cabeca;
            }
            nivel = novoNivel;
        }
        No<T> novo = new No<>(valor, novoNivel);
        for (int i = 0; i < novoNivel; i++) {
            novo.proximos[i] = atualizar[i].proximos[i];
            atualizar[i].proximos[i] = novo;
        }
        tamanho++;
        return true;
    }

    public boolean remover(T valor) {
        if (valor == null) {
            return false;
        }

        No<T>[] atualizar = novoVetor();
        No<T> alvo = predecessor(valor, atualizar).proximos[0];
        if (alvo == null || alvo.valor.compareTo(valor) != 0) {
            return false;
        }

        for (int i = 0; i < alvo.proximos.length; i++) {
            atualizar[i].proximos[i] = alvo.proximos[i];
        }
        while (nivel > 1 && cabeca.proximos[nivel - 1] == null) {
            nivel--;
        }
        tamanho--;
        return true;
    }

    public T menor() {
        if (estaVazia()) {
            throw new NoSuchElementException("Skip list vazia");
        }

        return cabeca.proximos[0].valor;
    }

    public T maior() {
        if (estaVazia()) {
            throw new NoSuchElementException("Skip list vazia");
        }

        No<T> n = cabeca;
        for (int i = nivel - 1; i >= 0; i--) {
            while (n.proximos[i] != null) {
                n = n.proximos[i];
            }
        }
        return n.valor;
    }

    public List<T> intervalo(T a, T b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Limites do intervalo não podem ser nulos");
        }
        if (a.compareTo(b) > 0) {
            throw new IllegalArgumentException("Início do intervalo maior que o fim");
        }

        List<T> resultado = new ArrayList<>();
        No<T> n = predecessor(a, null).proximos[0];
        while (n != null && n.valor.compareTo(b) <= 0) {
            resultado.add(n.valor);
            n = n.proximos[0];
        }
        return resultado;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private No<T> atual = cabeca.proximos[0];

            @Override
            public boolean hasNext() {
                return atual != null;
            }

            @Override
            public T next() {
                if (atual == null) {
                    throw new NoSuchElementException("Não há mais elementos");
                }

                T v = atual.valor;
                atual = atual.proximos[0];
                return v;
            }
        };
    }

    public void imprimir() {
        if (estaVazia()) {
            System.out.println("(skip list vazia)");
            return;
        }

        for (int i = nivel - 1; i >= 0; i--) {
            StringBuilder sb = new StringBuilder(String.format("Nível %2d: ", i));
            No<T> noNivel = cabeca.proximos[i];
            for (No<T> base = cabeca.proximos[0]; base != null; base = base.proximos[0]) {
                String texto = String.valueOf(base.valor);
                if (base == noNivel) {
                    sb.append(texto);
                    noNivel = noNivel.proximos[i];
                } else {
                    sb.append((noNivel != null ? "-" : " ").repeat(texto.length()));
                }
                if (base.proximos[0] != null) {
                    sb.append(noNivel != null ? "--" : "  ");
                }
            }
            System.out.println(sb.toString().stripTrailing());
        }
    }

    private No<T> predecessor(T valor, No<T>[] atualizar) {
        No<T> n = cabeca;
        for (int i = nivel - 1; i >= 0; i--) {
            while (n.proximos[i] != null && n.proximos[i].valor.compareTo(valor) < 0) {
                n = n.proximos[i];
            }
            if (atualizar != null) {
                atualizar[i] = n;
            }
        }
        return n;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private No<T>[] novoVetor() {
        return (No<T>[]) new No[NIVEL_MAXIMO];
    }

    private int sortearNivel() {
        int n = 1;
        while (n < NIVEL_MAXIMO && aleatorio.nextDouble() < PROBABILIDADE) {
            n++;
        }
        return n;
    }
}

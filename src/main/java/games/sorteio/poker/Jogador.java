package games.sorteio.poker;

import java.util.ArrayList;
import java.util.List;

public class Jogador {

    private final String      nome;
    private final boolean     humano;
    private final List<Carta> mao = new ArrayList<>();
    private int     fichas;
    private int     apostaRodada;
    private int     totalApostado;
    private boolean desistiu;
    private boolean participando;

    public Jogador(String nome, boolean humano, int fichas) {
        this.nome = nome;
        this.humano = humano;
        this.fichas = fichas;
    }

    public void novaMao() {
        mao.clear();
        apostaRodada = 0;
        totalApostado = 0;
        desistiu = false;
        participando = fichas > 0;
    }

    public int apostar(int valor) {
        int real = Math.max(0, Math.min(valor, fichas));
        fichas -= real;
        apostaRodada += real;
        totalApostado += real;
        return real;
    }

    public void receber(int valor) {
        fichas += valor;
    }

    public void novaRodada() {
        apostaRodada = 0;
    }

    public void desistir() {
        desistiu = true;
    }

    public boolean emJogo() {
        return participando && !desistiu;
    }

    public boolean podeAgir() {
        return emJogo() && fichas > 0;
    }

    public boolean allIn() {
        return emJogo() && fichas == 0;
    }

    public String getNome() {
        return nome;
    }

    public boolean isHumano() {
        return humano;
    }

    public List<Carta> getMao() {
        return mao;
    }

    public int getFichas() {
        return fichas;
    }

    public int getApostaRodada() {
        return apostaRodada;
    }

    public int getTotalApostado() {
        return totalApostado;
    }

    public boolean isParticipando() {
        return participando;
    }

    // Usado apenas em testes para montar cenários de potes.
    void definirAposta(int total, boolean desistiu) {
        this.participando = true;
        this.totalApostado = total;
        this.desistiu = desistiu;
    }

    @Override
    public String toString() {
        return nome;
    }
}

package application.sistemas.animal.zoologico.reptil;

public class Iguana extends Reptil {

    public Iguana(String nome, int idade) {
        super(nome, idade);
    }

    public void subirArvore() {
        System.out.println(getNome() + " está subindo em uma árvore.");
    }

    @Override
    public void emitirSom() {
        System.out.println(getNome() + " faz um som grave ao se sentir ameaçada.");
    }
}

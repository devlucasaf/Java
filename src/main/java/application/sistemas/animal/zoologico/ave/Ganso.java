package application.sistemas.animal.zoologico.ave;

public class Ganso extends Ave {

    public Ganso(String nome, int idade) {
        super(nome, idade);
    }

    public void nadar() {
        System.out.println(getNome() + " está nadando no lago.");
    }

    @Override
    public void emitirSom() {
        System.out.println(getNome() + " grasna alto!");
    }
}


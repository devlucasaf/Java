package application.sistemas.animal.zoologico.mamifero;

import application.sistemas.animal.zoologico.Animal;
import application.sistemas.animal.zoologico.Sexo;

public abstract class Mamifero extends Animal {

    public Mamifero(String nome, int idade) {
        super(nome, idade);
    }

    public Mamifero(String nome, int idade, Sexo sexo) {
        super(nome, idade, sexo);
    }

    public void amamentar() {
        if (getSexo() == Sexo.FEMEA) {
            System.out.println(getNome() + " esta amamentando.");
        } else {
            System.out.println(getNome() + " nao pode amamentar.");
        }
    }
}

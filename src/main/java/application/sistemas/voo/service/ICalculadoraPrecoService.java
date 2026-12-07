package application.sistemas.voo.service;

import application.sistemas.voo.enums.ClasseAssento;
import application.sistemas.voo.model.Voo;

public interface ICalculadoraPrecoService {
    double calcular(Voo voo, ClasseAssento classe);
}

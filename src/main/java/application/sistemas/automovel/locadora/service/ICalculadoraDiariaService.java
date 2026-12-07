package application.sistemas.automovel.locadora.service;

import application.sistemas.automovel.locadora.model.Locacao;

public interface ICalculadoraDiariaService {
    double calcular(Locacao locacao);
}

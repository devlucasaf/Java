package application.sistemas.restaurante.model;

public interface Promocional {
    String  getDescricaoPromocao();
    double  calcularDesconto();
    boolean isEmPromocao();
}


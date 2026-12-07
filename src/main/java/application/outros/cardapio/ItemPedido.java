package application.outros.cardapio;

import application.sistemas.restaurante.ItemCardapio;

public class ItemPedido {
    public final ItemCardapio  item;
    public int                 quantidade;

    public ItemPedido(ItemCardapio item, int quantidade) {
        this.item = item;
        this.quantidade = quantidade;
    }
}

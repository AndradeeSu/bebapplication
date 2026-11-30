package com.project.store.models;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ItemPedidoService {

    @Autowired
    ItemPedidoDAO itemPedidoDAO;

    // Insere um item no pedido
    public void inserirItem(ItemPedido item) {
        itemPedidoDAO.inserirItem(item);
    }

    // Obtém todos os itens de um pedido
    public List<ItemPedido> obterItensPorPedido(int idPedido) {
        return itemPedidoDAO.obterItensPorPedido(idPedido);
    }
}
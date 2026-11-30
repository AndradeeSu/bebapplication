
package com.project.store.models;

// POJO - Plain Old Java Object

import java.math.BigDecimal;
import java.util.Map;

public class ItemPedido {

    private int idItemPedido;
    private int idPedido;
    private int idProduto;
    private String nomeProdutoSnapshot;
    private BigDecimal precoUnitario;
    private int quantidade;
    private BigDecimal subtotal;

    // Construtor vazio
    public ItemPedido() {}

    // Construtor para INSERT (sem IDs)
    public ItemPedido(int idProduto, int quantidade) {
        this.idProduto = idProduto;
        this.quantidade = quantidade;
    }

    // Construtor para INSERT (com dados do produto)
    public ItemPedido(int idProduto, String nomeProdutoSnapshot,
                      BigDecimal precoUnitario, int quantidade, BigDecimal subtotal) {
        this.idProduto = idProduto;
        this.nomeProdutoSnapshot = nomeProdutoSnapshot;
        this.precoUnitario = precoUnitario;
        this.quantidade = quantidade;
        this.subtotal = subtotal;
    }

    // Construtor para INSERT (com ID do pedido)
    public ItemPedido(int idPedido, int idProduto, String nomeProdutoSnapshot,
                      BigDecimal precoUnitario, int quantidade, BigDecimal subtotal) {
        this.idPedido = idPedido;
        this.idProduto = idProduto;
        this.nomeProdutoSnapshot = nomeProdutoSnapshot;
        this.precoUnitario = precoUnitario;
        this.quantidade = quantidade;
        this.subtotal = subtotal;
    }

    // Construtor para SELECT (com todos os IDs)
    public ItemPedido(int idItemPedido, int idPedido, int idProduto, String nomeProdutoSnapshot, 
                      BigDecimal precoUnitario,
                      int quantidade, BigDecimal subtotal) {
        this.idItemPedido = idItemPedido;
        this.idPedido = idPedido;
        this.idProduto = idProduto;
        this.nomeProdutoSnapshot = nomeProdutoSnapshot;
        this.precoUnitario = precoUnitario;
        this.quantidade = quantidade;
        this.subtotal = subtotal;
    }

    // Getters
    public int getIdItemPedido() {
        return idItemPedido;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public int getIdProduto() {
        return idProduto;
    }

    public String getNomeProdutoSnapshot() {
        return nomeProdutoSnapshot;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    // Setters
    public void setIdItemPedido(int idItemPedido) {
        this.idItemPedido = idItemPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public void setIdProduto(int idProduto) {
        this.idProduto = idProduto;
    }

    public void setNomeProdutoSnapshot(String nomeProdutoSnapshot) {
        this.nomeProdutoSnapshot = nomeProdutoSnapshot;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    // Converte um registro do banco (Map) para um objeto ItemPedido
    public static ItemPedido converterRegistros(Map<String, Object> registro) {
        int idItemPedido = (int) registro.get("id_item_pedido");
        int idPedido = (int) registro.get("id_pedido");
        int idProduto = (int) registro.get("id_produto");
        String nomeSnapshot = (String) registro.get("nome_produto_snapshot");
        BigDecimal precoUnitario = (BigDecimal) registro.get("preco_unitario");
        int quantidade = (int) registro.get("quantidade");
        BigDecimal subtotal = (BigDecimal) registro.get("subtotal");

        return new ItemPedido(idItemPedido, idPedido, idProduto, nomeSnapshot, precoUnitario, quantidade, subtotal);
    }
}

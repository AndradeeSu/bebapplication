
package com.project.store.models;

import java.math.BigDecimal;

// POJO - Plain Old Java Object

public class ItemCarrinho {

    private Produto produto;
    private int quantidade;

    // Construtor vazio
    public ItemCarrinho() {}

    // Construtor com produto e quantidade
    public ItemCarrinho(Produto produto, int quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
    }

    // Getters
    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    // Setters
    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    // Retorna o subtotal do item
    public BigDecimal getSubtotal() {
        if (produto != null && produto.getPreco() != null) {
            return produto.getPreco().multiply(BigDecimal.valueOf(quantidade));
        }

        return BigDecimal.ZERO;
    }

    // Retorna o ID do produto
    public int getIdProduto() {
        return produto != null ? produto.getIdProduto() : 0;
    }

    // Retorna o nome do produto
    public String getNomeProdutoSnapshot() {
        return produto != null ? produto.getNome() : "";
    }

    // Retorna o preço unitário do produto
    public BigDecimal getPrecoUnitario() {
        return produto != null ? produto.getPreco() : BigDecimal.ZERO;
    }
}

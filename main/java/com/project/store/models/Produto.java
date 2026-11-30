
package com.project.store.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class Produto {

    private int idProduto;
    private int idCategoria;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private Integer quantidadeEstoque;
    private String caminhoImagem;
    private boolean ativo = true;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    private String nomeCategoria;

    // Construtores

    public Produto() {
    }

    // Construtor para cadastro
    public Produto(int idCategoria, String nome, String descricao,
                   BigDecimal preco, Integer quantidadeEstoque, String caminhoImagem) {

        this.idCategoria = idCategoria;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
        this.caminhoImagem = caminhoImagem;
        this.ativo = true;
    }

    // Construtor completo
    public Produto(int idProduto, int idCategoria, String nome,
                   String descricao, BigDecimal preco, Integer quantidadeEstoque, String caminhoImagem,
                   boolean ativo, LocalDateTime criadoEm, LocalDateTime atualizadoEm) {

        this.idProduto = idProduto;
        this.idCategoria = idCategoria;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
        this.caminhoImagem = caminhoImagem;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    // Getters

    public int getIdProduto() {
        return idProduto;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public String getCaminhoImagem() {
        return caminhoImagem;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public String getNomeCategoria() {
        return nomeCategoria;
    }

    // Setters

    public void setIdProduto(int idProduto) {
        this.idProduto = idProduto;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
       this.quantidadeEstoque = quantidadeEstoque;
    }

    public void setCaminhoImagem(String caminhoImagem) {
        this.caminhoImagem = caminhoImagem;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public void setAtualizadoEm(LocalDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }

    public void setNomeCategoria(String nomeCategoria) {
        this.nomeCategoria = nomeCategoria;
    }

    // Converte os registros do banco de dados em objeto Produto
    public static Produto converterRegistros(Map<String, Object> registro) {

        int idProduto = (int) registro.get("id_produto");
        int idCategoria = (int) registro.get("id_categoria");
        String nome = (String) registro.get("nome");
        String descricao = (String) registro.get("descricao");
        BigDecimal preco = (BigDecimal) registro.get("preco");
        Integer quantidadeEstoque = (Integer) registro.get("quantidade_estoque");
        String caminhoImagem = (String) registro.get("caminho_imagem");
        boolean ativo = (boolean) registro.get("ativo");

        LocalDateTime criadoEm = registro.get("criado_em") != null
                ? ((java.sql.Timestamp) registro.get("criado_em")).toLocalDateTime()
                : null;

        LocalDateTime atualizadoEm = registro.get("atualizado_em") != null
                ? ((java.sql.Timestamp) registro.get("atualizado_em")).toLocalDateTime()
                : null;

        Produto produto = new Produto(
                idProduto, idCategoria, nome, descricao, preco, quantidadeEstoque,
                caminhoImagem, ativo, criadoEm, atualizadoEm
        );

        if (registro.containsKey("nome_categoria")) {
            produto.setNomeCategoria((String) registro.get("nome_categoria"));
        }

        return produto;
    }
}

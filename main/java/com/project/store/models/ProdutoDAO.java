
package com.project.store.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;

@Repository
public class ProdutoDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // Insere um novo produto
    public int inserirProduto(Produto p) {

        String sql = "INSERT INTO produto(id_categoria, nome, descricao, preco, quantidade_estoque, caminho_imagem, ativo) VALUES (?, ?, ?, ?, ?, ?, ?)";

        Object[] obj = new Object[7];

        obj[0] = p.getIdCategoria();
        obj[1] = p.getNome();
        obj[2] = p.getDescricao();
        obj[3] = p.getPreco();
        obj[4] = p.getQuantidadeEstoque() == null ? 0 : p.getQuantidadeEstoque();
        obj[5] = p.getCaminhoImagem();
        obj[6] = p.isAtivo();

        jdbc.update(sql, obj);

        return jdbc.queryForObject(
                "SELECT MAX(id_produto) FROM produto",
                Integer.class
        );
    }

    // Obtém um produto pelo ID
    public Produto obterProduto(int idProduto) {

        String sql = "SELECT p.*, c.nome AS nome_categoria FROM produto p JOIN categoria c ON p.id_categoria = c.id_categoria WHERE p.id_produto = ?";

        Map<String, Object> registro = jdbc.queryForMap(sql, idProduto);

        return Produto.converterRegistros(registro);
    }

    // Obtém todos os produtos
    public List<Produto> obterTodosProdutos() {

        String sql = "SELECT p.*, c.nome AS nome_categoria FROM produto p JOIN categoria c ON p.id_categoria = c.id_categoria ORDER BY p.nome";

        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql);
        List<Produto> aux = new ArrayList<>();

        for (Map<String, Object> reg : listaRegistros) {
            aux.add(Produto.converterRegistros(reg));
        }

        return aux;
    }

    // Obtém somente os produtos ativos
    public List<Produto> obterProdutosAtivos() {

        String sql = "SELECT p.*, c.nome AS nome_categoria FROM produto p JOIN categoria c ON p.id_categoria = c.id_categoria WHERE p.ativo = TRUE ORDER BY p.nome";

        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql);
        List<Produto> aux = new ArrayList<>();

        for (Map<String, Object> reg : listaRegistros) {
            aux.add(Produto.converterRegistros(reg));
        }

        return aux;
    }

    // Busca produtos no catálogo por nome, descrição ou categoria
    public List<Produto> buscarCatalogo(String busca, Integer idCategoria) {

        StringBuilder sql = new StringBuilder(
                "SELECT p.*, c.nome AS nome_categoria FROM produto p JOIN categoria c ON p.id_categoria = c.id_categoria WHERE p.ativo = TRUE AND c.ativo = TRUE"
        );

        List<Object> params = new ArrayList<>();

        if (busca != null && !busca.isBlank()) {

            sql.append(" AND (LOWER(p.nome) LIKE ? OR LOWER(p.descricao) LIKE ?)");

            String termo = "%" + busca.trim().toLowerCase() + "%";

            params.add(termo);
            params.add(termo);
        }

        if (idCategoria != null && idCategoria > 0) {
            sql.append(" AND p.id_categoria = ?");
            params.add(idCategoria);
        }

        sql.append(" ORDER BY p.nome");

        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql.toString(), params.toArray());

        List<Produto> aux = new ArrayList<>();

        for (Map<String, Object> reg : listaRegistros) {
            aux.add(Produto.converterRegistros(reg));
        }

        return aux;
    }

    // Atualiza os dados do produto
    public void atualizarProduto(int idProduto, Produto p) {

        String sql = "UPDATE produto SET id_categoria = ?, nome = ?, descricao = ?, preco = ?, caminho_imagem = ?, ativo = ?, atualizado_em = NOW() WHERE id_produto = ?";

        Object[] obj = new Object[7];

        obj[0] = p.getIdCategoria();
        obj[1] = p.getNome();
        obj[2] = p.getDescricao();
        obj[3] = p.getPreco();
        obj[4] = p.getCaminhoImagem();
        obj[5] = p.isAtivo();
        obj[6] = idProduto;

        jdbc.update(sql, obj);
    }


    public boolean baixarEstoque(int idProduto, int quantidade) {
        String sql = "UPDATE produto "
                + "SET quantidade_estoque = quantidade_estoque - ?, atualizado_em = NOW() "
                + "WHERE id_produto = ? AND ativo = TRUE AND quantidade_estoque >= ?";

        return jdbc.update(sql, quantidade, idProduto, quantidade) == 1;
    }

    // Deleta ou inativa um produto
    public void deletarProduto(int idProduto) {
        excluirOuInativar(idProduto);
    }

    public static class EstoqueInsuficienteException extends RuntimeException {
        public EstoqueInsuficienteException(String nomeProduto) {
            super("Confira a quantidade de " + nomeProduto
                    + ". A quantidade solicitada não está disponível.");
        }
    }

    // Verifica se o produto possui itens em pedidos antes de excluir
    public void excluirOuInativar(int idProduto) {

        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM item_pedido WHERE id_produto = ?",Integer.class,idProduto);

        if (count != null && count > 0) {
            jdbc.update("UPDATE produto SET ativo = FALSE WHERE id_produto = ?",idProduto);

        } else {
            jdbc.update("DELETE FROM produto WHERE id_produto = ?",idProduto);
        }
    }
}

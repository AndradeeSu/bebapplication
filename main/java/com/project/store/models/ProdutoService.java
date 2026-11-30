
package com.project.store.models;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProdutoService {

    @Autowired
    ProdutoDAO produtoDAO;

    // Insere um produto
    public int inserirProduto(Produto p) {
        return produtoDAO.inserirProduto(p);
    }

    // Obtém um produto pelo ID
    public Produto obterProduto(int idProduto) {
        return produtoDAO.obterProduto(idProduto);
    }

    // Obtém todos os produtos
    public List<Produto> obterTodosProdutos() {
        return produtoDAO.obterTodosProdutos();
    }

    // Obtém os produtos ativos
    public List<Produto> obterProdutosAtivos() {
        return produtoDAO.obterProdutosAtivos();
    }

    // Busca produtos no catálogo
    public List<Produto> buscarCatalogo(String busca, Integer idCategoria) {
        return produtoDAO.buscarCatalogo(busca, idCategoria);
    }

    // Lista as categorias disponíveis no enum
    public List<Categoria> listarCategorias() {
        return Arrays.asList(Categoria.values());
    }

    // Atualiza um produto
    public void atualizarProduto(int idProduto, Produto p) {
        produtoDAO.atualizarProduto(idProduto, p);
    }

    // Deleta um produto
    public void deletarProduto(int idProduto) {
        produtoDAO.deletarProduto(idProduto);
    }

    // Exclui ou inativa um produto
    public void excluirOuInativar(int idProduto) {
        produtoDAO.excluirOuInativar(idProduto);
    }
}

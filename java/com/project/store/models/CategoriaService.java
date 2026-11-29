
package com.project.store.models;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CategoriaService {

    @Autowired
    CategoriaDAO categoriaDAO;

    // INSERT de uma categoria
    public int inserirCategoria(Categoria categoria) {
        return categoriaDAO.inserirCategoria(categoria);
    }

    // SELECT de uma categoria pelo ID
    public Categoria obterCategoria(int idCategoria) {
        return categoriaDAO.obterCategoria(idCategoria);
    }

    // SELECT de todas as categorias
    public List<Categoria> obterTodasCategorias() {
        return categoriaDAO.obterTodasCategorias();
    }

    // SELECT de categorias ativas
    public List<Categoria> obterCategoriasAtivas() {
        return categoriaDAO.obterCategoriasAtivas();
    }

    // UPDATE de uma categoria
    public void atualizarCategoria(int idCategoria, Categoria categoria) {
        categoriaDAO.atualizarCategoria(idCategoria, categoria);
    }

    // DELETE de uma categoria
    public void deletarCategoria(int idCategoria) {
        categoriaDAO.deletarCategoria(idCategoria);
    }

}

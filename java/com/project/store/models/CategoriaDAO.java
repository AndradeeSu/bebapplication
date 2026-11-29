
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
public class CategoriaDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // INSERT de uma categoria
    public int inserirCategoria(Categoria categoria) {
        String sql = "INSERT INTO categoria(nome, descricao, ativo) VALUES (?, ?, ?)";

        Object[] obj = new Object[3];
        obj[0] = categoria.getNome();
        obj[1] = categoria.getDescricao();
        obj[2] = categoria.isAtivo();

        jdbc.update(sql, obj);

        return jdbc.queryForObject("SELECT MAX(id_categoria) FROM categoria", Integer.class);
    }

    // SELECT de uma categoria pelo ID
    public Categoria obterCategoria(int idCategoria) {
        String sql = "SELECT * FROM categoria WHERE id_categoria = ?";
        Map<String, Object> registro = jdbc.queryForMap(sql, idCategoria);

        return Categoria.converterRegistros(registro);
    }

    // SELECT de todas as categorias
    public List<Categoria> obterTodasCategorias() {
        String sql = "SELECT * FROM categoria ORDER BY nome";
        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql);

        ArrayList<Categoria> aux = new ArrayList<>();

        for (Map<String, Object> registro : listaRegistros) {
            aux.add(Categoria.converterRegistros(registro));
        }

        return aux;
    }

    // SELECT de categorias ativas
    public List<Categoria> obterCategoriasAtivas() {
        String sql = "SELECT * FROM categoria WHERE ativo = TRUE ORDER BY nome";
        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql);

        ArrayList<Categoria> aux = new ArrayList<>();

        for (Map<String, Object> registro : listaRegistros) {
            aux.add(Categoria.converterRegistros(registro));
        }

        return aux;
    }

    // UPDATE de uma categoria
    public void atualizarCategoria(int idCategoria, Categoria categoria) {
        String sql = "UPDATE categoria SET nome = ?, descricao = ?, ativo = ? WHERE id_categoria = ?";

        Object[] obj = new Object[4];
        obj[0] = categoria.getNome();
        obj[1] = categoria.getDescricao();
        obj[2] = categoria.isAtivo();
        obj[3] = idCategoria;

        jdbc.update(sql, obj);
    }

    // DELETE de uma categoria
    // Se houver produtos vinculados, apenas inativa a categoria
    public void deletarCategoria(int idCategoria) {
        String sql = "SELECT COUNT(*) FROM produto WHERE id_categoria = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, idCategoria);

        if (count != null && count > 0) {
            jdbc.update("UPDATE categoria SET ativo = FALSE WHERE id_categoria = ?", idCategoria);
        } else {
            jdbc.update("DELETE FROM categoria WHERE id_categoria = ?", idCategoria);
        }
    }
}

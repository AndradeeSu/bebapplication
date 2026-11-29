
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
public class UsuarioDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // Insere um usuário no banco de dados
    public int inserirUsuario(Usuario u) {
        String sql = "INSERT INTO usuario(nome, email, senha_hash, tipo_usuario, ativo) " + "VALUES (?, ?, ?, ?, ?)";

        Object[] obj = new Object[5];
        obj[0] = u.getNome();
        obj[1] = u.getEmail();
        obj[2] = u.getSenhaHash();
        obj[3] = u.getTipoUsuario();
        obj[4] = u.isAtivo();

        jdbc.update(sql, obj);

        return jdbc.queryForObject("SELECT MAX(id_usuario) FROM usuario",Integer.class);
    }

    // Obtém um usuário pelo seu ID
    public Usuario obterUsuario(int idUsuario) {
        String sql = "SELECT * FROM usuario WHERE id_usuario = ?";
        Map<String, Object> registro = jdbc.queryForMap(sql, idUsuario);
        return Usuario.converterRegistros(registro);
    }

    // Obtém um usuário pelo seu e-mail
    public Usuario obterPorEmail(String email) {
        String sql = "SELECT * FROM usuario WHERE email = ?";
        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql, email);
        if (listaRegistros.isEmpty()) {
            return null;
        }

        return Usuario.converterRegistros(listaRegistros.get(0));
    }

    // Obtém todos os usuários cadastrados
    public List<Usuario> obterTodosUsuarios() {

        String sql = "SELECT * FROM usuario ORDER BY nome";

        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql);

        List<Usuario> aux = new ArrayList<>();

        for (Map<String, Object> reg : listaRegistros) {
            aux.add(Usuario.converterRegistros(reg));
        }

        return aux;
    }
}

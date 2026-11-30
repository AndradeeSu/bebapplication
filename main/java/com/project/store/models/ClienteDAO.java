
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
public class ClienteDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // INSERT de um cliente
    public int inserirCliente(Cliente cliente) {
        String sql = "INSERT INTO cliente(id_usuario, telefone, cep, logradouro, numero, complemento, bairro, cidade, uf, ativo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Object[] obj = new Object[10];
        obj[0] = cliente.getIdUsuario();
        obj[1] = cliente.getTelefone();
        obj[2] = cliente.getCep();
        obj[3] = cliente.getLogradouro();
        obj[4] = cliente.getNumero();
        obj[5] = cliente.getComplemento();
        obj[6] = cliente.getBairro();
        obj[7] = cliente.getCidade();
        obj[8] = cliente.getUf();
        obj[9] = cliente.isAtivo();

        jdbc.update(sql, obj);

        return jdbc.queryForObject("SELECT MAX(id_cliente) FROM cliente", Integer.class);
    }

    // SELECT de um cliente pelo ID
    public Cliente obterCliente(int idCliente) {
        String sql = "SELECT c.*, u.nome AS nome_usuario, u.email AS email_usuario " +
                     "FROM cliente c " +
                     "JOIN usuario u ON c.id_usuario = u.id_usuario " +
                     "WHERE c.id_cliente = ?";

        Map<String, Object> registro = jdbc.queryForMap(sql, idCliente);

        return Cliente.converterRegistros(registro);
    }

    // SELECT de um cliente pelo ID do usuário
    public Cliente obterPorUsuarioId(int idUsuario) {
        String sql = "SELECT c.*, u.nome AS nome_usuario, u.email AS email_usuario " +
                     "FROM cliente c " +
                     "JOIN usuario u ON c.id_usuario = u.id_usuario " +
                     "WHERE c.id_usuario = ?";

        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql, idUsuario);

        if (listaRegistros.isEmpty()) {
            return null;
        }

        return Cliente.converterRegistros(listaRegistros.get(0));
    }

    // SELECT de todos os clientes
    public List<Cliente> obterTodosClientes() {
        String sql = "SELECT c.*, u.nome AS nome_usuario, u.email AS email_usuario " +
                     "FROM cliente c " +
                     "JOIN usuario u ON c.id_usuario = u.id_usuario " +
                     "ORDER BY u.nome";

        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql);

        ArrayList<Cliente> aux = new ArrayList<>();

        for (Map<String, Object> registro : listaRegistros) {
            aux.add(Cliente.converterRegistros(registro));
        }

        return aux;
    }
}

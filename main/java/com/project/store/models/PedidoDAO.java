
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
public class PedidoDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // Insere um novo pedido
    public int inserirPedido(Pedido p) {

        String sql = "INSERT INTO pedido(numero_pedido, id_cliente, status, tipo_pagamento, total, modalidade_recebimento, observacao) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING id_pedido";

        Object[] obj = new Object[7];

        obj[0] = p.getNumeroPedido();
        obj[1] = p.getIdCliente();
        obj[2] = p.getStatus().name();
        obj[3] = p.getTipoPagamento().name();
        obj[4] = p.getTotal();
        obj[5] = p.getModalidadeRecebimento();
        obj[6] = p.getObservacao();

        return jdbc.queryForObject(sql, Integer.class, obj);
    }

    // Atualiza o status do pedido
    public void atualizarStatus(int idPedido,
                                StatusPedido novoStatus,
                                String motivoCancelamento) {

        String sql = "UPDATE pedido SET status = ?, motivo_cancelamento = ?, atualizado_em = NOW() WHERE id_pedido = ?";

        Object[] obj = new Object[3];

        obj[0] = novoStatus.name();
        obj[1] = motivoCancelamento;
        obj[2] = idPedido;

        jdbc.update(sql, obj);
    }

    // Obtém um pedido pelo ID
    public Pedido obterPedido(int idPedido) {

        String sql = "SELECT p.*, u.nome AS nome_cliente "
                + "FROM pedido p "
                + "JOIN cliente c ON p.id_cliente = c.id_cliente "
                + "JOIN usuario u ON c.id_usuario = u.id_usuario "
                + "WHERE p.id_pedido = ?";

        Map<String, Object> registro = jdbc.queryForMap(sql, idPedido);

        return Pedido.converterRegistros(registro);
    }

    // Obtém todos os pedidos
    public List<Pedido> obterTodosPedidos() {

        String sql = "SELECT p.*, u.nome AS nome_cliente "
                + "FROM pedido p "
                + "JOIN cliente c ON p.id_cliente = c.id_cliente "
                + "JOIN usuario u ON c.id_usuario = u.id_usuario "
                + "ORDER BY p.criado_em DESC";

        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql);
        List<Pedido> aux = new ArrayList<>();

        for (Map<String, Object> reg : listaRegistros) {
            aux.add(Pedido.converterRegistros(reg));
        }

        return aux;
    }

    // Obtém um pedido pelo número
    public Pedido obterPedidoPorNumero(String numeroPedido) {

        String sql = "SELECT p.*, u.nome AS nome_cliente "
                + "FROM pedido p "
                + "JOIN cliente c ON p.id_cliente = c.id_cliente "
                + "JOIN usuario u ON c.id_usuario = u.id_usuario "
                + "WHERE p.numero_pedido = ?";

        List<Map<String, Object>> listaRegistros =
                jdbc.queryForList(sql, numeroPedido);

        if (listaRegistros.isEmpty()) {
            return null;
        }

        return Pedido.converterRegistros(listaRegistros.get(0));
    }

    // Obtém os pedidos de um cliente
    public List<Pedido> obterPedidosPorCliente(int idCliente) {

        String sql = "SELECT p.*, u.nome AS nome_cliente "
                + "FROM pedido p "
                + "JOIN cliente c ON p.id_cliente = c.id_cliente "
                + "JOIN usuario u ON c.id_usuario = u.id_usuario "
                + "WHERE p.id_cliente = ? "
                + "ORDER BY p.criado_em DESC";

        List<Map<String, Object>> listaRegistros =
                jdbc.queryForList(sql, idCliente);

        List<Pedido> aux = new ArrayList<>();

        for (Map<String, Object> reg : listaRegistros) {
            aux.add(Pedido.converterRegistros(reg));
        }

        return aux;
    }
}

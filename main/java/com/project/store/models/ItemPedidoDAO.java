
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
public class ItemPedidoDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // INSERT de um item do pedido
    public void inserirItem(ItemPedido item) {
        String sql = "INSERT INTO item_pedido(id_pedido, id_produto, nome_produto_snapshot, preco_unitario, quantidade, subtotal) VALUES (?, ?, ?, ?, ?, ?)";

        Object[] obj = new Object[6];
        obj[0] = item.getIdPedido();
        obj[1] = item.getIdProduto();
        obj[2] = item.getNomeProdutoSnapshot();
        obj[3] = item.getPrecoUnitario();
        obj[4] = item.getQuantidade();
        obj[5] = item.getSubtotal();

        jdbc.update(sql, obj);
    }

    // SELECT de todos os itens de um pedido
    public List<ItemPedido> obterItensPorPedido(int idPedido) {
        String sql = "SELECT * FROM item_pedido WHERE id_pedido = ?";
        List<Map<String, Object>> listaRegistros = jdbc.queryForList(sql, idPedido);

        ArrayList<ItemPedido> aux = new ArrayList<>();

        for (Map<String, Object> registro : listaRegistros) {
            aux.add(ItemPedido.converterRegistros(registro));
        }

        return aux;
    }

}

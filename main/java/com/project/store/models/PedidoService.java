
package com.project.store.models;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.Comparator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    @Autowired
    PedidoDAO pedidoDAO;

    @Autowired
    ProdutoDAO produtoDAO;

    @Autowired
    ItemPedidoDAO itemPedidoDAO;

    // Cria um pedido e seus itens de forma transacional
    @Transactional
    public String criarPedidoTransacional(Cliente cliente,
                                          List<ItemCarrinho> carrinho,
                                          String modalidadeRecebimento,
                                          TipoPagamento tipoPagamento,
                                          String observacao) {

        String numeroPedido = "SUB-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        BigDecimal total = BigDecimal.ZERO;

        List<ItemCarrinho> itensOrdenados = carrinho.stream()
        .sorted(Comparator.comparingInt(ItemCarrinho::getIdProduto))
        .toList();

        for (ItemCarrinho item : itensOrdenados) {
            int quantidade = item.getQuantidade();

            if (quantidade <= 0 || !produtoDAO.baixarEstoque(item.getIdProduto(), quantidade)) {
                throw new ProdutoDAO.EstoqueInsuficienteException(item.getProduto().getNome());
            }

            total = total.add(item.getSubtotal());
        }

        Pedido p = new Pedido(
                numeroPedido,
                cliente.getIdCliente(),
                StatusPedido.PENDENTE,
                tipoPagamento,
                total,
                modalidadeRecebimento,
                observacao
        );

        int idPedido = pedidoDAO.inserirPedido(p);

        // Insere os produtos relacionados ao pedido
        for (ItemCarrinho item : carrinho) {

            ItemPedido ip = new ItemPedido(
                    idPedido,
                    item.getProduto().getIdProduto(),
                    item.getProduto().getNome(),
                    item.getProduto().getPreco(),
                    item.getQuantidade(),
                    item.getSubtotal()
            );

            itemPedidoDAO.inserirItem(ip);
        }

        return numeroPedido;
    }
    

    // Obtém um pedido com seus respectivos itens
    public Pedido obterPedidoComItens(int idPedido) {

        Pedido p = pedidoDAO.obterPedido(idPedido);

        p.setItens(itemPedidoDAO.obterItensPorPedido(idPedido));

        return p;
    }

    // Obtém um pedido pelo número
    public Pedido obterPedidoPorNumero(String numeroPedido) {
        return pedidoDAO.obterPedidoPorNumero(numeroPedido);
    }

    // Obtém todos os pedidos
    public List<Pedido> obterTodosPedidos() {
        return pedidoDAO.obterTodosPedidos();
    }

    // Obtém os pedidos de um cliente
    public List<Pedido> obterPedidosPorCliente(int idCliente) {
        return pedidoDAO.obterPedidosPorCliente(idCliente);
    }

    // Altera o status do pedido
    @Transactional
    public void alterarStatusPedido(int idPedido,
                                    StatusPedido novoStatus,
                                    String motivoCancelamento) {

        if (novoStatus == StatusPedido.CANCELADO
                && (motivoCancelamento == null || motivoCancelamento.isBlank())) {

            throw new IllegalArgumentException(
                    "É obrigatório informar o motivo do cancelamento."
            );
        }

        pedidoDAO.atualizarStatus(
                idPedido,
                novoStatus,
                motivoCancelamento
        );
    }
}

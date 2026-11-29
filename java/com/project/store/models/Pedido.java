
package com.project.store.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Pedido {

    private int idPedido;
    private String numeroPedido;
    private int idCliente;
    private StatusPedido status;
    private TipoPagamento tipoPagamento;
    private BigDecimal total;
    private String modalidadeRecebimento;

    private String observacao;
    private String motivoCancelamento;
    private LocalDateTime criadoEm;
    private LocalDateTime atualizadoEm;

    private String nomeCliente;
    private Cliente cliente;
    private List<ItemPedido> itens = new ArrayList<>();

    // Construtores

    public Pedido() {
    }

    // Construtor para cadastro de pedido
    public Pedido(String numeroPedido, int idCliente,
                  StatusPedido status, TipoPagamento tipoPagamento,
                  BigDecimal total, String modalidadeRecebimento,
                  String observacao) {

        this.numeroPedido = numeroPedido;
        this.idCliente = idCliente;
        this.status = status;
        this.tipoPagamento = tipoPagamento;
        this.total = total;
        this.modalidadeRecebimento = modalidadeRecebimento;
        this.observacao = observacao;
    }

    // Construtor com motivo de cancelamento
    public Pedido(String numeroPedido, int idCliente,
                  StatusPedido status, TipoPagamento tipoPagamento,
                  BigDecimal total, String modalidadeRecebimento,
                  String observacao, String motivoCancelamento) {

        this(numeroPedido, idCliente, status, tipoPagamento,
                total, modalidadeRecebimento, observacao);

        this.motivoCancelamento = motivoCancelamento;
    }

    // Construtor completo
    public Pedido(int idPedido, String numeroPedido, int idCliente,
                  StatusPedido status, TipoPagamento tipoPagamento,
                  BigDecimal total, String modalidadeRecebimento,
                  String observacao, String motivoCancelamento,
                  LocalDateTime criadoEm, LocalDateTime atualizadoEm) {

        this(numeroPedido, idCliente, status, tipoPagamento,
                total, modalidadeRecebimento, observacao,
                motivoCancelamento);

        this.idPedido = idPedido;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    // Getters

    public int getIdPedido() {
        return idPedido;
    }

    public String getNumeroPedido() {
        return numeroPedido;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public TipoPagamento getTipoPagamento() {
        return tipoPagamento;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getModalidadeRecebimento() {
        return modalidadeRecebimento;
    }

    public String getObservacao() {
        return observacao;
    }

    public String getMotivoCancelamento() {
        return motivoCancelamento;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    // Setters

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public void setNumeroPedido(String numeroPedido) {
        this.numeroPedido = numeroPedido;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public void setTipoPagamento(TipoPagamento tipoPagamento) {
        this.tipoPagamento = tipoPagamento;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public void setModalidadeRecebimento(String modalidadeRecebimento) {
        this.modalidadeRecebimento = modalidadeRecebimento;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public void setMotivoCancelamento(String motivoCancelamento) {
        this.motivoCancelamento = motivoCancelamento;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public void setAtualizadoEm(LocalDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens;
    }

    // Converte os registros do banco de dados em objeto Pedido
    public static Pedido converterRegistros(Map<String, Object> registro) {

        int idPedido = (int) registro.get("id_pedido");
        String numeroPedido = (String) registro.get("numero_pedido");
        int idCliente = (int) registro.get("id_cliente");

        StatusPedido status = registro.get("status") != null
                ? StatusPedido.valueOf(registro.get("status").toString())
                : null;

        TipoPagamento tipoPagamento = registro.get("tipo_pagamento") != null
                ? TipoPagamento.valueOf(registro.get("tipo_pagamento").toString())
                : null;

        BigDecimal total = (BigDecimal) registro.get("total");
        String modalidade = (String) registro.get("modalidade_recebimento");

        String observacao = (String) registro.get("observacao");
        String motivo = (String) registro.get("motivo_cancelamento");

        LocalDateTime criado = registro.get("criado_em") != null
                ? ((java.sql.Timestamp) registro.get("criado_em")).toLocalDateTime()
                : null;

        LocalDateTime atualizado = registro.get("atualizado_em") != null
                ? ((java.sql.Timestamp) registro.get("atualizado_em")).toLocalDateTime()
                : null;

        Pedido pedido = new Pedido(
                idPedido, numeroPedido, idCliente, status,
                tipoPagamento, total, modalidade, observacao,
                motivo, criado, atualizado
        );

        if (registro.containsKey("nome_cliente")) {
            pedido.setNomeCliente((String) registro.get("nome_cliente"));
        }

        return pedido;
    }
}

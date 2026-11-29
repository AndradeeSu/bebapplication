
package com.project.store.models;

// POJO - Plain Old Java Object

import java.util.Map;

public class Cliente {

    private int idCliente;
    private int idUsuario;
    private String telefone;
    private String cep;
    private String logradouro;
    private String numero;
    private String complemento;
    private String bairro;
    private String cidade;
    private String uf;
    private boolean ativo = true;

    private String nomeUsuario;
    private String emailUsuario;

    // Construtor vazio
    public Cliente() {}

    // Construtor para INSERT (sem id)
    public Cliente(int idUsuario, String telefone, String cep, String logradouro,
                   String numero, String complemento, String bairro, String cidade, String uf) {
        this.idUsuario = idUsuario;
        this.telefone = telefone;
        this.cep = cep;
        this.logradouro = logradouro;
        this.numero = numero;
        this.complemento = complemento;
        this.bairro = bairro;
        this.cidade = cidade;
        this.uf = uf;
        this.ativo = true;
    }

    // Construtor para SELECT (com id)
    public Cliente(int idCliente, int idUsuario, String telefone, String cep, String logradouro,
                   String numero, String complemento, String bairro, String cidade, String uf, boolean ativo) {
        this.idCliente = idCliente;
        this.idUsuario = idUsuario;
        this.telefone = telefone;
        this.cep = cep;
        this.logradouro = logradouro;
        this.numero = numero;
        this.complemento = complemento;
        this.bairro = bairro;
        this.cidade = cidade;
        this.uf = uf;
        this.ativo = ativo;
    }

    // Getters
    public int getIdCliente() {
        return idCliente;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getCep() {
        return cep;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public String getUf() {
        return uf;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public String getEmailUsuario() {
        return emailUsuario;
    }

    // Setters
    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public void setEmailUsuario(String emailUsuario) {
        this.emailUsuario = emailUsuario;
    }

    // Retorna o endereço completo formatado
    public String getEnderecoFormatado() {
        return logradouro + ", " + numero
                + (complemento != null && !complemento.isBlank() ? " (" + complemento + ")" : "")
                + " - " + bairro + ", " + cidade + "/" + uf + " - CEP: " + cep;
    }

    // Converte um registro do banco (Map) para um objeto Cliente
    public static Cliente converterRegistros(Map<String, Object> registro) {
        int idCliente = (int) registro.get("id_cliente");
        int idUsuario = (int) registro.get("id_usuario");
        String telefone = (String) registro.get("telefone");
        String cep = (String) registro.get("cep");
        String logradouro = (String) registro.get("logradouro");
        String numero = (String) registro.get("numero");
        String complemento = (String) registro.get("complemento");
        String bairro = (String) registro.get("bairro");
        String cidade = (String) registro.get("cidade");
        String uf = (String) registro.get("uf");
        boolean ativo = (boolean) registro.get("ativo");

        Cliente cliente = new Cliente(idCliente, idUsuario, telefone, cep, logradouro,
                numero, complemento, bairro, cidade, uf, ativo);

        if (registro.containsKey("nome_usuario")) {
            cliente.setNomeUsuario((String) registro.get("nome_usuario"));
        }

        if (registro.containsKey("email_usuario")) {
            cliente.setEmailUsuario((String) registro.get("email_usuario"));
        }

        return cliente;
    }
}

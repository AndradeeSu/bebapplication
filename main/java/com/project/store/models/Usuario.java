
package com.project.store.models;

import java.time.LocalDateTime;
import java.util.Map;

public class Usuario {

    private int idUsuario;
    private String nome;
    private String email;
    private String senhaHash;
    private String tipoUsuario;
    private boolean ativo = true;
    private LocalDateTime criadoEm;

    // Construtores

    public Usuario() {
    }

    public Usuario(String nome, String email, String senhaHash, String tipoUsuario) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.tipoUsuario = tipoUsuario;
        this.ativo = true;
    }

    public Usuario(int idUsuario, String nome, String email, String senhaHash,
            String tipoUsuario, boolean ativo, LocalDateTime criadoEm) {

        this.idUsuario = idUsuario;
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.tipoUsuario = tipoUsuario;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
    }

    // Getters

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    // Setters

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    // Converte os registros do banco de dados em objeto Usuario
    public static Usuario converterRegistros(Map<String, Object> registro) {

        int idUsuario = (int) registro.get("id_usuario");
        String nome = (String) registro.get("nome");
        String email = (String) registro.get("email");
        String senhaHash = (String) registro.get("senha_hash");
        String tipoUsuario = (String) registro.get("tipo_usuario");
        boolean ativo = (boolean) registro.get("ativo");

        LocalDateTime criadoEm = registro.get("criado_em") != null? ((java.sql.Timestamp) registro.get("criado_em")).toLocalDateTime(): null;

        return new Usuario(idUsuario, nome, email, senhaHash,tipoUsuario, ativo, criadoEm);
    }
}

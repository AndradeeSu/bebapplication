package com.project.store.models;

import java.time.LocalDateTime;
import java.util.Map;

public class Categoria {

    private int idCategoria;
    private String nome;
    private String descricao;
    private boolean ativo = true;
    private LocalDateTime criadoEm;

    public Categoria() {}

    public Categoria(String nome, String descricao, boolean ativo) {
        this.nome = nome;
        this.descricao = descricao;
        this.ativo = ativo;
    }

    public Categoria(int idCategoria, String nome, String descricao, boolean ativo, LocalDateTime criadoEm) {
        this.idCategoria = idCategoria;
        this.nome = nome;
        this.descricao = descricao;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
    }

    // Converte um registro do banco (Map) para um objeto Categoria
    public static Categoria converterRegistros(Map<String, Object> registro) {
        int idCategoria = (int) registro.get("id_categoria");
        String nome = (String) registro.get("nome");
        String descricao = (String) registro.get("descricao");
        boolean ativo = (boolean) registro.get("ativo");
        LocalDateTime criadoEm = registro.get("criado_em") != null ?
            ((java.sql.Timestamp) registro.get("criado_em")).toLocalDateTime() : null;

        return new Categoria(idCategoria, nome, descricao, ativo, criadoEm);
    }

    public int getIdCategoria() { 
        return idCategoria; 
    }

    public void setIdCategoria(int idCategoria) { 
        this.idCategoria = idCategoria; 
    }

    public String getNome() { 
        return nome; 
    }
    public void setNome(String nome) { 
        this.nome = nome; 
    }

    public String getDescricao() { 
        return descricao; 
    }

    public void setDescricao(String descricao) { 
        this.descricao = descricao; 
    }

    public boolean isAtivo() { 
        return ativo; 
    }

    public void setAtivo(boolean ativo) { 
        this.ativo = ativo; 
    }

    public LocalDateTime getCriadoEm() { 
        return criadoEm; 
    }

    public void setCriadoEm(LocalDateTime criadoEm) { 
        this.criadoEm = criadoEm; 
    }
}

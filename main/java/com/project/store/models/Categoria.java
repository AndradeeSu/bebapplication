package com.project.store.models;

public enum Categoria {

    ESPELHOS(1, "Espelhos"),
    AGENDAS(2, "Agendas"),
    CHAVEIROS(3, "Chaveiros"),
    BOTTONS(4, "Bottons"),
    AZULEJOS(6, "Azulejos 20x20"),
    GARRAFAS(7, "Garrafas"),
    COPOS(8, "Copos"),
    CANECAS(9, "Canecas"),
    MOUSE_PAD(11, "Mouse Pad");

    private final int idCategoria;
    private final String descricao;

    Categoria(int idCategoria, String descricao) {
        this.idCategoria = idCategoria;
        this.descricao = descricao;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public String getDescricao() {
        return descricao;
    }
}

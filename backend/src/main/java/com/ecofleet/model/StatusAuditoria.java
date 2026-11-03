package com.ecofleet.model;

public enum StatusAuditoria {
    NORMAL("Dentro dos parâmetros normais de rendimento"),
    ATENCAO("Rendimento levemente abaixo da meta esperada"),
    CRITICO("Desvio severo ou inconsistência de capacidade");

    private final String descricao;

    StatusAuditoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}

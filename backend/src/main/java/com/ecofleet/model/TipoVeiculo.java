package com.ecofleet.model;

public enum TipoVeiculo {
    TOCO("Caminhão Toco (2 Eixos)", 300.0, 5.0),
    TRUCK("Caminhão Truck (3 Eixos)", 600.0, 3.2),
    CARRETA("Cavalo Mecânico / Carreta (5+ Eixos)", 1000.0, 2.1);

    private final String descricao;
    private final Double capacidadePadraoTanque;
    private final Double metaPadraoKmL;

    TipoVeiculo(String descricao, Double capacidadePadraoTanque, Double metaPadraoKmL) {
        this.descricao = descricao;
        this.capacidadePadraoTanque = capacidadePadraoTanque;
        this.metaPadraoKmL = metaPadraoKmL;
    }

    public String getDescricao() {
        return descricao;
    }

    public Double getCapacidadePadraoTanque() {
        return capacidadePadraoTanque;
    }

    public Double getMetaPadraoKmL() {
        return metaPadraoKmL;
    }
}

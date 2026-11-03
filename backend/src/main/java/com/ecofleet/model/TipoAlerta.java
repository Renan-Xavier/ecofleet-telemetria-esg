package com.ecofleet.model;

public enum TipoAlerta {
    CAPACIDADE_EXCEDIDA("Litros abastecidos excedem a capacidade máxima do tanque do veículo"),
    CONSUMO_ANOMALO("Rendimento km/l está severamente abaixo da meta estipulada"),
    ODOMETRO_INCONSISTENTE("Quilometragem informada é menor ou igual ao último registro");

    private final String descricao;

    TipoAlerta(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}

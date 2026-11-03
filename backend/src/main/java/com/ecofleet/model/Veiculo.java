package com.ecofleet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "veiculos")
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String placa;

    @Column(nullable = false, length = 80)
    private String modelo;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_veiculo", nullable = false, length = 30)
    private TipoVeiculo tipoVeiculo;

    @Column(name = "capacidade_tanque", nullable = false, precision = 8, scale = 2)
    private BigDecimal capacidadeTanque;

    @Column(name = "meta_consumo_kml", nullable = false, precision = 5, scale = 2)
    private BigDecimal metaConsumoKmL;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    public Veiculo() {
    }

    public Veiculo(String placa, String modelo, TipoVeiculo tipoVeiculo, BigDecimal capacidadeTanque, BigDecimal metaConsumoKmL) {
        this.placa = placa.toUpperCase().trim();
        this.modelo = modelo;
        this.tipoVeiculo = tipoVeiculo;
        this.capacidadeTanque = capacidadeTanque;
        this.metaConsumoKmL = metaConsumoKmL;
        this.ativo = true;
        this.criadoEm = LocalDateTime.now();
    }

    @PrePersist
    public void prePersist() {
        if (this.criadoEm == null) {
            this.criadoEm = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa.toUpperCase().trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public TipoVeiculo getTipoVeiculo() {
        return tipoVeiculo;
    }

    public void setTipoVeiculo(TipoVeiculo tipoVeiculo) {
        this.tipoVeiculo = tipoVeiculo;
    }

    public BigDecimal getCapacidadeTanque() {
        return capacidadeTanque;
    }

    public void setCapacidadeTanque(BigDecimal capacidadeTanque) {
        this.capacidadeTanque = capacidadeTanque;
    }

    public BigDecimal getMetaConsumoKmL() {
        return metaConsumoKmL;
    }

    public void setMetaConsumoKmL(BigDecimal metaConsumoKmL) {
        this.metaConsumoKmL = metaConsumoKmL;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}

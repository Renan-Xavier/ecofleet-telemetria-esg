package com.ecofleet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "abastecimentos")
public class Abastecimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @Column(name = "data_abastecimento", nullable = false)
    private LocalDate dataAbastecimento;

    @Column(name = "km_atual", nullable = false)
    private Integer kmAtual;

    @Column(name = "km_anterior", nullable = false)
    private Integer kmAnterior;

    @Column(name = "km_rodado", nullable = false)
    private Integer kmRodado;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal litros;

    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "preco_litro", nullable = false, precision = 6, scale = 3)
    private BigDecimal precoLitro;

    @Column(nullable = false, length = 100)
    private String posto;

    @Column(name = "tipo_combustivel", nullable = false, length = 30)
    private String tipoCombustivel = "DIESEL_S10";

    @Column(name = "consumo_kml", nullable = false, precision = 6, scale = 2)
    private BigDecimal consumoKmL;

    @Column(name = "emissao_co2e_kg", nullable = false, precision = 10, scale = 3)
    private BigDecimal emissaoCo2eKg;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_auditoria", nullable = false, length = 20)
    private StatusAuditoria statusAuditoria;

    @Column(length = 255)
    private String observacao;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    public Abastecimento() {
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

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    public LocalDate getDataAbastecimento() {
        return dataAbastecimento;
    }

    public void setDataAbastecimento(LocalDate dataAbastecimento) {
        this.dataAbastecimento = dataAbastecimento;
    }

    public Integer getKmAtual() {
        return kmAtual;
    }

    public void setKmAtual(Integer kmAtual) {
        this.kmAtual = kmAtual;
    }

    public Integer getKmAnterior() {
        return kmAnterior;
    }

    public void setKmAnterior(Integer kmAnterior) {
        this.kmAnterior = kmAnterior;
    }

    public Integer getKmRodado() {
        return kmRodado;
    }

    public void setKmRodado(Integer kmRodado) {
        this.kmRodado = kmRodado;
    }

    public BigDecimal getLitros() {
        return litros;
    }

    public void setLitros(BigDecimal litros) {
        this.litros = litros;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public BigDecimal getPrecoLitro() {
        return precoLitro;
    }

    public void setPrecoLitro(BigDecimal precoLitro) {
        this.precoLitro = precoLitro;
    }

    public String getPosto() {
        return posto;
    }

    public void setPosto(String posto) {
        this.posto = posto;
    }

    public String getTipoCombustivel() {
        return tipoCombustivel;
    }

    public void setTipoCombustivel(String tipoCombustivel) {
        this.tipoCombustivel = tipoCombustivel;
    }

    public BigDecimal getConsumoKmL() {
        return consumoKmL;
    }

    public void setConsumoKmL(BigDecimal consumoKmL) {
        this.consumoKmL = consumoKmL;
    }

    public BigDecimal getEmissaoCo2eKg() {
        return emissaoCo2eKg;
    }

    public void setEmissaoCo2eKg(BigDecimal emissaoCo2eKg) {
        this.emissaoCo2eKg = emissaoCo2eKg;
    }

    public StatusAuditoria getStatusAuditoria() {
        return statusAuditoria;
    }

    public void setStatusAuditoria(StatusAuditoria statusAuditoria) {
        this.statusAuditoria = statusAuditoria;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}

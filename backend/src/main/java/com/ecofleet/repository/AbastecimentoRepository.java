package com.ecofleet.repository;

import com.ecofleet.model.Abastecimento;
import com.ecofleet.model.StatusAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AbastecimentoRepository extends JpaRepository<Abastecimento, Long> {

    Optional<Abastecimento> findTopByVeiculoIdOrderByKmAtualDesc(Long veiculoId);

    Page<Abastecimento> findAllByOrderByDataAbastecimentoDescIdDesc(Pageable pageable);

    Page<Abastecimento> findByVeiculoIdOrderByDataAbastecimentoDescIdDesc(Long veiculoId, Pageable pageable);

    List<Abastecimento> findTop15ByOrderByDataAbastecimentoDescIdDesc();

    @Query("SELECT COALESCE(SUM(a.kmRodado), 0) FROM Abastecimento a")
    Long sumTotalKmRodado();

    @Query("SELECT COALESCE(SUM(a.litros), 0) FROM Abastecimento a")
    BigDecimal sumTotalLitros();

    @Query("SELECT COALESCE(SUM(a.valorTotal), 0) FROM Abastecimento a")
    BigDecimal sumTotalValor();

    @Query("SELECT COALESCE(SUM(a.emissaoCo2eKg), 0) FROM Abastecimento a")
    BigDecimal sumTotalEmissaoCo2eKg();

    long countByStatusAuditoria(StatusAuditoria status);
}

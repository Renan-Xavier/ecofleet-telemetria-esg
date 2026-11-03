package com.ecofleet.repository;

import com.ecofleet.model.AlertaDesvio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlertaDesvioRepository extends JpaRepository<AlertaDesvio, Long> {
    List<AlertaDesvio> findByResolvidoFalseOrderByCriadoEmDesc();
    long countByResolvidoFalse();
}

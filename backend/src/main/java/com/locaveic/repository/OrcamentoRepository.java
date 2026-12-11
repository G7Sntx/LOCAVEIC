package com.locaveic.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.locaveic.model.Orcamento;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Long>, JpaSpecificationExecutor<Orcamento> {

    /** Somente orçamentos PENDENTES expiram; aprovados e convertidos não são afetados (RN-09). */
    @Modifying
    @Query("""
            update Orcamento o set o.status = com.locaveic.model.StatusOrcamento.EXPIRADO
            where o.status = com.locaveic.model.StatusOrcamento.PENDENTE and o.dataValidade < :agora
            """)
    int expirarVencidos(@Param("agora") LocalDateTime agora);
}

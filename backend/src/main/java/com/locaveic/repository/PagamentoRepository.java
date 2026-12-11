package com.locaveic.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.locaveic.model.Pagamento;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long>, JpaSpecificationExecutor<Pagamento> {

    List<Pagamento> findByContratoIdOrderById(Long contratoId);

    /** Soma dos pagamentos confirmados no período (retorna nulo quando não há registros). */
    @Query("""
            select sum(p.valor) from Pagamento p
            where p.status = com.locaveic.model.StatusPagamento.CONFIRMADO
              and p.dataPagamento >= :inicio and p.dataPagamento <= :fim
            """)
    BigDecimal faturamento(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("""
            select sum(p.valor) from Pagamento p
            where p.status = com.locaveic.model.StatusPagamento.CONFIRMADO
              and p.dataPagamento >= :inicio and p.dataPagamento <= :fim
              and p.contrato.filialRetirada.id = :filialId
            """)
    BigDecimal faturamentoDaFilial(@Param("filialId") Long filialId,
                                   @Param("inicio") LocalDateTime inicio,
                                   @Param("fim") LocalDateTime fim);
}

package com.locaveic.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.locaveic.model.Contrato;

public interface ContratoRepository extends JpaRepository<Contrato, Long>, JpaSpecificationExecutor<Contrato> {

    boolean existsByOrcamentoId(Long orcamentoId);

    Optional<Contrato> findByOrcamentoId(Long orcamentoId);

    /** Contratos ativos do veículo cujo período se sobrepõe ao informado (RN-03). */
    @Query("""
            select count(c) from Contrato c
            where c.veiculo.id = :veiculoId
              and c.status = com.locaveic.model.StatusContrato.ATIVO
              and c.orcamento.periodoInicio <= :fim and c.orcamento.periodoFim >= :inicio
            """)
    long contarConflitos(@Param("veiculoId") Long veiculoId,
                         @Param("inicio") LocalDate inicio,
                         @Param("fim") LocalDate fim);

    @Query("select c from Contrato c where c.orcamento.condutor.cliente.id = :clienteId order by c.id desc")
    List<Contrato> doCliente(@Param("clienteId") Long clienteId);
}

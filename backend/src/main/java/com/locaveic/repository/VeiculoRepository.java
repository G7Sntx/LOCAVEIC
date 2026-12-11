package com.locaveic.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.locaveic.model.StatusDisponibilidade;
import com.locaveic.model.Veiculo;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long>, JpaSpecificationExecutor<Veiculo> {

    boolean existsByPlaca(String placa);

    boolean existsByPlacaAndIdNot(String placa, Long id);

    long countByStatusDisponibilidade(StatusDisponibilidade status);

    long countByFilialIdAndStatusDisponibilidade(Long filialId, StatusDisponibilidade status);

    long countByFilialId(Long filialId);

    /** Veículos livres de impedimento e sem contrato ativo sobreposto ao período (RN-03 e RN-04). */
    @Query("""
            select v from Veiculo v
            where upper(v.categoria) = :categoria
              and v.statusDisponibilidade <> com.locaveic.model.StatusDisponibilidade.EM_MANUTENCAO
              and not exists (
                  select c.id from Contrato c
                  where c.veiculo = v
                    and c.status = com.locaveic.model.StatusContrato.ATIVO
                    and c.orcamento.periodoInicio <= :fim
                    and c.orcamento.periodoFim >= :inicio)
            order by v.placa
            """)
    List<Veiculo> disponiveis(@Param("categoria") String categoria,
                              @Param("inicio") LocalDate inicio,
                              @Param("fim") LocalDate fim);

    @Query("""
            select v from Veiculo v
            where upper(v.categoria) = :categoria
              and v.filial.id = :filialId
              and v.statusDisponibilidade <> com.locaveic.model.StatusDisponibilidade.EM_MANUTENCAO
              and not exists (
                  select c.id from Contrato c
                  where c.veiculo = v
                    and c.status = com.locaveic.model.StatusContrato.ATIVO
                    and c.orcamento.periodoInicio <= :fim
                    and c.orcamento.periodoFim >= :inicio)
            order by v.placa
            """)
    List<Veiculo> disponiveisNaFilial(@Param("categoria") String categoria,
                                      @Param("filialId") Long filialId,
                                      @Param("inicio") LocalDate inicio,
                                      @Param("fim") LocalDate fim);
}

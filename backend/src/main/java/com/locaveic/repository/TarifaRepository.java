package com.locaveic.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.locaveic.model.TarifaLocacao;

public interface TarifaRepository extends JpaRepository<TarifaLocacao, Long> {

    List<TarifaLocacao> findAllByOrderByCategoriaVeiculoAscVigenciaInicioDesc();

    @Query("""
            select t from TarifaLocacao t
            where upper(t.categoriaVeiculo) = :categoria and t.ativo = true
              and t.vigenciaInicio <= :agora and t.vigenciaFim >= :agora
            order by t.vigenciaInicio desc
            """)
    List<TarifaLocacao> vigentes(@Param("categoria") String categoria, @Param("agora") LocalDateTime agora);

    /** Conta tarifas ativas da categoria cuja vigência se sobrepõe ao intervalo (ignora a própria tarifa na edição). */
    @Query("""
            select count(t) from TarifaLocacao t
            where upper(t.categoriaVeiculo) = :categoria and t.ativo = true and t.id <> :ignorarId
              and t.vigenciaInicio <= :fim and t.vigenciaFim >= :inicio
            """)
    long contarSobreposicoes(@Param("categoria") String categoria,
                             @Param("inicio") LocalDateTime inicio,
                             @Param("fim") LocalDateTime fim,
                             @Param("ignorarId") Long ignorarId);
}

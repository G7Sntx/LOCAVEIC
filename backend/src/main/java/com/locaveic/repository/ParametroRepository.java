package com.locaveic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.locaveic.model.ParametroElegibilidade;

public interface ParametroRepository extends JpaRepository<ParametroElegibilidade, Long> {

    List<ParametroElegibilidade> findAllByOrderByCategoriaVeiculoAscDataAtualizacaoDesc();

    @Query("select p from ParametroElegibilidade p where upper(p.categoriaVeiculo) = :categoria and p.ativo = true")
    List<ParametroElegibilidade> ativosDaCategoria(@Param("categoria") String categoria);
}

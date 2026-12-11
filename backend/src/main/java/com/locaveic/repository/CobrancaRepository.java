package com.locaveic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.locaveic.model.CobrancaAdicional;

public interface CobrancaRepository extends JpaRepository<CobrancaAdicional, Long>,
        JpaSpecificationExecutor<CobrancaAdicional> {

    List<CobrancaAdicional> findByContratoIdOrderById(Long contratoId);

    List<CobrancaAdicional> findByVistoriaIdOrderById(Long vistoriaId);
}

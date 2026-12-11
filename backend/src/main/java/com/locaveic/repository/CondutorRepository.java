package com.locaveic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.locaveic.model.Condutor;

public interface CondutorRepository extends JpaRepository<Condutor, Long> {

    List<Condutor> findAllByOrderByNome();

    List<Condutor> findByClienteIdOrderByNome(Long clienteId);
}

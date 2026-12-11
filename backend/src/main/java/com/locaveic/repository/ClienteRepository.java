package com.locaveic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.locaveic.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findAllByOrderByNome();

    List<Cliente> findByNomeContainingIgnoreCaseOrDocumentoContainingOrderByNome(String nome, String documento);

    boolean existsByDocumento(String documento);

    boolean existsByDocumentoAndIdNot(String documento, Long id);
}

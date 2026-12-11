package com.locaveic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.locaveic.model.Filial;

public interface FilialRepository extends JpaRepository<Filial, Long> {

    List<Filial> findAllByOrderByNome();

    List<Filial> findByAtivoTrueOrderByNome();
}

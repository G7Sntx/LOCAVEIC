package com.locaveic.repository;

import java.util.List;

import org.springframework.data.repository.Repository;

import com.locaveic.model.VistoriaFoto;

public interface VistoriaFotoRepository extends Repository<VistoriaFoto, Long> {

    VistoriaFoto save(VistoriaFoto foto);

    List<VistoriaFoto> findByVistoriaIdOrderById(Long vistoriaId);
}

package com.locaveic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.Repository;

import com.locaveic.model.TipoVistoria;
import com.locaveic.model.Vistoria;

/**
 * Estende apenas {@link Repository}: não expõe update nem delete, reforçando a imutabilidade
 * das vistorias (RN-05).
 */
public interface VistoriaRepository extends Repository<Vistoria, Long> {

    Vistoria save(Vistoria vistoria);

    Optional<Vistoria> findById(Long id);

    List<Vistoria> findByContratoIdOrderByDataHoraAsc(Long contratoId);

    Optional<Vistoria> findFirstByContratoIdAndTipoOrderByDataHoraDesc(Long contratoId, TipoVistoria tipo);
}

package com.locaveic.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.CobrancaResponse;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.CobrancaAdicional;
import com.locaveic.model.StatusCobranca;
import com.locaveic.model.Usuario;
import com.locaveic.repository.CobrancaRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

/** Avaliação e aprovação do valor de avarias por gestor ou administrador (RN-08). */
@Service
@RequiredArgsConstructor
@Transactional
public class CobrancaService {

    private final CobrancaRepository cobrancaRepository;
    private final Mapeador mapeador;

    @Transactional(readOnly = true)
    public List<CobrancaResponse> listar(StatusCobranca status, Long contratoId) {
        Specification<CobrancaAdicional> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (status != null) {
                filtros.add(cb.equal(root.get("status"), status));
            }
            if (contratoId != null) {
                filtros.add(cb.equal(root.get("contrato").get("id"), contratoId));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };
        return cobrancaRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "dataGeracao")).stream()
                .map(mapeador::cobranca).toList();
    }

    /**
     * Define o valor da avaria, registra quem aprovou e quando, e gera a cobrança.
     * A aprovação e a geração acontecem na mesma operação, por isso o estado final é GERADA.
     */
    public CobrancaResponse aprovar(Long id, BigDecimal valor, Usuario aprovador) {
        CobrancaAdicional c = cobrancaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cobrança não encontrada."));
        if (c.getStatus() != StatusCobranca.PENDENTE_AVALIACAO) {
            throw new RegraNegocioException("Esta cobrança não está pendente de avaliação. Situação atual: "
                    + c.getStatus() + ".");
        }
        c.setValor(valor.setScale(2, RoundingMode.HALF_UP));
        c.setUsuarioAprovacao(aprovador);
        c.setDataAprovacao(LocalDateTime.now());
        c.setStatus(StatusCobranca.GERADA);
        return mapeador.cobranca(cobrancaRepository.save(c));
    }
}

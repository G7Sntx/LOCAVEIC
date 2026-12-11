package com.locaveic.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.PagamentoRequest;
import com.locaveic.dto.PagamentoResponse;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.*;
import com.locaveic.repository.PagamentoRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

/**
 * Pagamentos presenciais registrados no sistema. Nascem PENDENTES, sem usuário de confirmação nem data;
 * ao confirmar, o sistema registra quem confirmou e quando (Financeiro e Indicadores.RF-03 e RF-04).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final ContratoService contratoService;
    private final Mapeador mapeador;

    @Transactional(readOnly = true)
    public List<PagamentoResponse> listar(Long contratoId, StatusPagamento status) {
        Specification<Pagamento> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (contratoId != null) {
                filtros.add(cb.equal(root.get("contrato").get("id"), contratoId));
            }
            if (status != null) {
                filtros.add(cb.equal(root.get("status"), status));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };
        return pagamentoRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(mapeador::pagamento).toList();
    }

    public PagamentoResponse registrar(PagamentoRequest r) {
        Contrato contrato = contratoService.buscar(r.contratoId());
        if (contrato.getStatus() == StatusContrato.CANCELADO) {
            throw new RegraNegocioException("Não é possível registrar pagamento em contrato cancelado.");
        }
        Pagamento p = new Pagamento();
        p.setContrato(contrato);
        p.setValor(r.valor());
        p.setStatus(StatusPagamento.PENDENTE);
        p.setUsuarioConfirmacao(null);
        p.setDataPagamento(null);
        return mapeador.pagamento(pagamentoRepository.save(p));
    }

    public PagamentoResponse confirmar(Long id, Usuario usuario) {
        Pagamento p = pagamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento não encontrado."));
        if (p.getStatus() != StatusPagamento.PENDENTE) {
            throw new RegraNegocioException("Este pagamento já foi confirmado.");
        }
        p.setStatus(StatusPagamento.CONFIRMADO);
        p.setUsuarioConfirmacao(usuario);
        p.setDataPagamento(LocalDateTime.now());
        return mapeador.pagamento(pagamentoRepository.save(p));
    }
}

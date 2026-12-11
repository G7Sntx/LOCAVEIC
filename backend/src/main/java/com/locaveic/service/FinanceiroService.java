package com.locaveic.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.CobrancaResponse;
import com.locaveic.dto.FinanceiroContratoResponse;
import com.locaveic.dto.PagamentoResponse;
import com.locaveic.model.*;
import com.locaveic.repository.CobrancaRepository;
import com.locaveic.repository.ContratoRepository;
import com.locaveic.repository.PagamentoRepository;

import lombok.RequiredArgsConstructor;

/**
 * Situação financeira por contrato: valor contratado, cobranças geradas e pagamentos.
 * Saldo = valor do contrato + cobranças geradas - pagamentos confirmados.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinanceiroService {

    private final ContratoRepository contratoRepository;
    private final CobrancaRepository cobrancaRepository;
    private final PagamentoRepository pagamentoRepository;
    private final ContratoService contratoService;
    private final Mapeador mapeador;

    public List<FinanceiroContratoResponse> listar(Long clienteId) {
        List<Contrato> contratos = clienteId == null
                ? contratoRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
                : contratoRepository.doCliente(clienteId);
        return contratos.stream().map(this::consolidar).toList();
    }

    public FinanceiroContratoResponse obter(Long contratoId) {
        return consolidar(contratoService.buscar(contratoId));
    }

    private FinanceiroContratoResponse consolidar(Contrato c) {
        List<CobrancaAdicional> cobrancas = cobrancaRepository.findByContratoIdOrderById(c.getId());
        List<Pagamento> pagamentos = pagamentoRepository.findByContratoIdOrderById(c.getId());

        BigDecimal totalCobrancas = cobrancas.stream()
                .filter(x -> x.getStatus() == StatusCobranca.GERADA && x.getValor() != null)
                .map(CobrancaAdicional::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal confirmado = soma(pagamentos, StatusPagamento.CONFIRMADO);
        BigDecimal pendente = soma(pagamentos, StatusPagamento.PENDENTE);
        BigDecimal saldo = c.getValorTotal().add(totalCobrancas).subtract(confirmado);

        Cliente cliente = c.getOrcamento().getCondutor().getCliente();
        List<CobrancaResponse> cobrancasDto = cobrancas.stream().map(mapeador::cobranca).toList();
        List<PagamentoResponse> pagamentosDto = pagamentos.stream().map(mapeador::pagamento).toList();
        return new FinanceiroContratoResponse(c.getId(), cliente.getId(), cliente.getNome(), c.getVeiculo().getPlaca(),
                c.getStatus(), c.getValorTotal(), cobrancasDto, totalCobrancas, pagamentosDto, confirmado, pendente, saldo);
    }

    private BigDecimal soma(List<Pagamento> pagamentos, StatusPagamento status) {
        return pagamentos.stream().filter(p -> p.getStatus() == status)
                .map(Pagamento::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

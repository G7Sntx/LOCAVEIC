package com.locaveic.service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.ContratoRequest;
import com.locaveic.dto.ContratoResponse;
import com.locaveic.exception.ConflitoException;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.*;
import com.locaveic.repository.ContratoRepository;
import com.locaveic.repository.OrcamentoRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

/** Conversão do orçamento em contrato, consulta e cancelamento (Contratos.RF-01 a RF-04, RN-02 a RN-04). */
@Service
@RequiredArgsConstructor
@Transactional
public class ContratoService {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ContratoRepository contratoRepository;
    private final OrcamentoRepository orcamentoRepository;
    private final VeiculoService veiculoService;
    private final FilialService filialService;
    private final Mapeador mapeador;

    public ContratoResponse criar(ContratoRequest r) {
        Orcamento o = orcamentoRepository.findById(r.orcamentoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Orçamento não encontrado."));
        validarOrcamento(o);

        Veiculo v = veiculoService.buscar(r.veiculoId());
        if (!v.getCategoria().equalsIgnoreCase(o.getCategoriaVeiculo())) {
            throw new RegraNegocioException("O veículo " + v.getPlaca() + " é da categoria " + v.getCategoria()
                    + ", mas o orçamento é da categoria " + o.getCategoriaVeiculo() + ".");
        }
        if (v.getStatusDisponibilidade() == StatusDisponibilidade.EM_MANUTENCAO) {
            throw new RegraNegocioException("O veículo " + v.getPlaca() + " está em manutenção e não pode ser contratado.");
        }
        Filial retirada = filialService.buscarAtiva(o.getFilialRetirada().getId());
        Filial devolucao = filialService.buscarAtiva(o.getFilialDevolucao().getId());

        if (contratoRepository.contarConflitos(v.getId(), o.getPeriodoInicio(), o.getPeriodoFim()) > 0) {
            throw new ConflitoException("O veículo " + v.getPlaca() + " já está reservado em período que se sobrepõe a "
                    + o.getPeriodoInicio().format(DATA) + " - " + o.getPeriodoFim().format(DATA) + ".");
        }

        Contrato c = new Contrato();
        c.setOrcamento(o);
        c.setVeiculo(v);
        c.setFilialRetirada(retirada);
        c.setFilialDevolucao(devolucao);
        c.setDataRetirada(null); // preenchida somente pela vistoria de retirada
        c.setDataDevolucaoPrevista(o.getPeriodoFim().atTime(23, 59));
        c.setValorTotal(o.getValorEstimado());
        c.setStatus(StatusContrato.ATIVO);
        Contrato salvo = contratoRepository.save(c);

        o.setStatus(StatusOrcamento.CONVERTIDO);
        orcamentoRepository.save(o);
        return mapeador.contrato(salvo);
    }

    @Transactional(readOnly = true)
    public List<ContratoResponse> listar(StatusContrato status, Long clienteId) {
        Specification<Contrato> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (status != null) {
                filtros.add(cb.equal(root.get("status"), status));
            }
            if (clienteId != null) {
                filtros.add(cb.equal(root.get("orcamento").get("condutor").get("cliente").get("id"), clienteId));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };
        return contratoRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(mapeador::contrato).toList();
    }

    @Transactional(readOnly = true)
    public ContratoResponse obter(Long id) {
        return mapeador.contrato(buscar(id));
    }

    /** Cancelamento antes da retirada libera o veículo (RF-04). Após a retirada, o encerramento é pela devolução. */
    public ContratoResponse cancelar(Long id) {
        Contrato c = buscar(id);
        if (c.getStatus() != StatusContrato.ATIVO) {
            throw new RegraNegocioException("Apenas contratos ativos podem ser cancelados. Situação atual: " + c.getStatus() + ".");
        }
        if (c.getDataRetirada() != null) {
            throw new RegraNegocioException(
                    "O veículo já foi retirado. Registre a vistoria de devolução para encerrar o contrato.");
        }
        c.setStatus(StatusContrato.CANCELADO);
        Veiculo v = c.getVeiculo();
        if (v.getStatusDisponibilidade() == StatusDisponibilidade.ALUGADO) {
            v.setStatusDisponibilidade(StatusDisponibilidade.DISPONIVEL);
        }
        return mapeador.contrato(contratoRepository.save(c));
    }

    public Contrato buscar(Long id) {
        return contratoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Contrato não encontrado."));
    }

    private void validarOrcamento(Orcamento o) {
        switch (o.getStatus()) {
            case CONVERTIDO -> throw new ConflitoException("Este orçamento já foi convertido em contrato.");
            case EXPIRADO -> throw new RegraNegocioException("O orçamento expirou. Solicite um novo orçamento.");
            case REPROVADO -> throw new RegraNegocioException("O orçamento foi reprovado e não pode virar contrato.");
            case PENDENTE -> throw new RegraNegocioException("O orçamento ainda não foi aprovado.");
            case APROVADO -> {
                // segue: só orçamento aprovado e com condutor elegível pode virar contrato
            }
        }
        if (o.getResultadoElegibilidade() == ResultadoElegibilidade.REPROVADO) {
            throw new RegraNegocioException("O condutor foi reprovado na avaliação de elegibilidade; não é possível gerar contrato.");
        }
        if (contratoRepository.existsByOrcamentoId(o.getId())) {
            throw new ConflitoException("Este orçamento já foi convertido em contrato.");
        }
    }
}

package com.locaveic.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.OrcamentoRequest;
import com.locaveic.dto.OrcamentoResponse;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.*;
import com.locaveic.repository.*;
import com.locaveic.service.regra.AvaliadorElegibilidade;
import com.locaveic.service.regra.AvaliadorElegibilidade.Resultado;
import com.locaveic.service.regra.CalculoOrcamento;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

/**
 * Solicitação, avaliação de elegibilidade e ciclo de vida do orçamento
 * (Orçamento e Elegibilidade.RF-01 a RF-07, RN-01, RN-07, RN-09 e RN-10).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class OrcamentoService {

    private static final int VALIDADE_DIAS = 7;
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final OrcamentoRepository orcamentoRepository;
    private final CondutorRepository condutorRepository;
    private final ContratoRepository contratoRepository;
    private final TarifaRepository tarifaRepository;
    private final ParametroRepository parametroRepository;
    private final FilialService filialService;
    private final Mapeador mapeador;

    /** RF-07: expira automaticamente os orçamentos pendentes vencidos. */
    @Scheduled(fixedDelay = 60_000)
    public void expirarAgendado() {
        expirarVencidos();
    }

    public int expirarVencidos() {
        return orcamentoRepository.expirarVencidos(LocalDateTime.now());
    }

    public OrcamentoResponse criar(OrcamentoRequest r) {
        if (r.periodoFim().isBefore(r.periodoInicio())) {
            throw new RegraNegocioException("O período final não pode ser anterior ao inicial.");
        }
        LocalDateTime agora = LocalDateTime.now();
        LocalDate hoje = agora.toLocalDate();
        if (r.periodoInicio().isBefore(hoje)) {
            throw new RegraNegocioException("O início do período não pode ser anterior à data atual.");
        }
        Condutor condutor = condutorRepository.findById(r.condutorId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Condutor não encontrado."));
        Filial retirada = filialService.buscarAtiva(r.filialRetiradaId());
        Filial devolucao = filialService.buscarAtiva(r.filialDevolucaoId());

        String categoria = r.categoriaVeiculo().trim().toUpperCase(Locale.ROOT);
        ParametroElegibilidade parametro = parametroRepository.ativosDaCategoria(categoria).stream().findFirst()
                .orElseThrow(() -> new RegraNegocioException(
                        "Não há parâmetros de elegibilidade ativos para a categoria " + categoria + "."));
        TarifaLocacao tarifa = tarifaRepository.vigentes(categoria, agora).stream().findFirst()
                .orElseThrow(() -> new RegraNegocioException(
                        "Não há tarifa vigente para a categoria " + categoria + "."));

        Resultado avaliacao = AvaliadorElegibilidade.avaliar(
                Mapeador.dadosCondutor(condutor), Mapeador.dadosParametro(parametro), hoje);
        long diarias = CalculoOrcamento.quantidadeDiarias(r.periodoInicio(), r.periodoFim());

        Orcamento o = new Orcamento();
        o.setCondutor(condutor);
        o.setFilialRetirada(retirada);
        o.setFilialDevolucao(devolucao);
        o.setParametroAplicado(parametro);
        o.setTarifaAplicada(tarifa);
        o.setCategoriaVeiculo(categoria);
        o.setPeriodoInicio(r.periodoInicio());
        o.setPeriodoFim(r.periodoFim());
        o.setHistoricoDeclarado(r.historicoDeclarado() == null || r.historicoDeclarado().isBlank()
                ? null : r.historicoDeclarado().trim());
        o.setResultadoElegibilidade(avaliacao.aprovado() ? ResultadoElegibilidade.APROVADO : ResultadoElegibilidade.REPROVADO);
        o.setExigeSeguroCaucao(avaliacao.maiorRisco());
        o.setStatus(StatusOrcamento.PENDENTE);
        o.setValorDiariaAplicada(tarifa.getValorDiaria());
        o.setValorEstimado(CalculoOrcamento.valorEstimado(diarias, tarifa.getValorDiaria()));
        o.setDataEmissao(agora);
        o.setDataValidade(agora.plusDays(VALIDADE_DIAS));
        return resposta(orcamentoRepository.save(o));
    }

    public List<OrcamentoResponse> listar(StatusOrcamento status, Long condutorId) {
        expirarVencidos();
        Specification<Orcamento> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (status != null) {
                filtros.add(cb.equal(root.get("status"), status));
            }
            if (condutorId != null) {
                filtros.add(cb.equal(root.get("condutor").get("id"), condutorId));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };
        return orcamentoRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "dataEmissao")).stream()
                .map(this::resposta).toList();
    }

    public OrcamentoResponse obter(Long id) {
        Orcamento o = buscar(id);
        expirarSeVencido(o);
        return resposta(o);
    }

    /** O cliente aceitou o orçamento. Bloqueado para condutor reprovado e para orçamento expirado. */
    @Transactional(noRollbackFor = RegraNegocioException.class)
    public OrcamentoResponse aprovar(Long id) {
        Orcamento o = buscar(id);
        verificarPendente(o, "aprovado");
        if (o.getResultadoElegibilidade() == ResultadoElegibilidade.REPROVADO) {
            throw new RegraNegocioException(
                    "O condutor foi reprovado na avaliação de elegibilidade; o orçamento não pode ser aprovado.");
        }
        o.setStatus(StatusOrcamento.APROVADO);
        return resposta(orcamentoRepository.save(o));
    }

    /** O cliente recusou o orçamento. */
    @Transactional(noRollbackFor = RegraNegocioException.class)
    public OrcamentoResponse reprovar(Long id) {
        Orcamento o = buscar(id);
        verificarPendente(o, "reprovado");
        o.setStatus(StatusOrcamento.REPROVADO);
        return resposta(orcamentoRepository.save(o));
    }

    private void verificarPendente(Orcamento o, String acao) {
        expirarSeVencido(o);
        if (o.getStatus() == StatusOrcamento.EXPIRADO) {
            throw new RegraNegocioException("O orçamento expirou em " + o.getDataValidade().format(DATA_HORA)
                    + ". Solicite um novo orçamento.");
        }
        if (o.getStatus() != StatusOrcamento.PENDENTE) {
            throw new RegraNegocioException("Apenas orçamentos pendentes podem ser " + acao
                    + ". Situação atual: " + o.getStatus() + ".");
        }
    }

    private void expirarSeVencido(Orcamento o) {
        if (o.getStatus() == StatusOrcamento.PENDENTE && o.getDataValidade().isBefore(LocalDateTime.now())) {
            o.setStatus(StatusOrcamento.EXPIRADO);
            orcamentoRepository.save(o);
        }
    }

    private Orcamento buscar(Long id) {
        return orcamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Orçamento não encontrado."));
    }

    private OrcamentoResponse resposta(Orcamento o) {
        Long contratoId = o.getStatus() == StatusOrcamento.CONVERTIDO
                ? contratoRepository.findByOrcamentoId(o.getId()).map(Contrato::getId).orElse(null)
                : null;
        return mapeador.orcamento(o, contratoId);
    }
}

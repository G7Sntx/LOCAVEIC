package com.locaveic.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.config.CobrancaProperties;
import com.locaveic.dto.*;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.*;
import com.locaveic.repository.*;
import com.locaveic.service.regra.CalculoOrcamento;
import com.locaveic.service.regra.ComparadorVistorias;
import com.locaveic.service.regra.ComparadorVistorias.DadosVistoria;
import com.locaveic.service.regra.ComparadorVistorias.Divergencia;
import com.locaveic.service.regra.ComparadorVistorias.Parametros;

import lombok.RequiredArgsConstructor;

/**
 * Vistorias de retirada e devolução. Depois de salvas, não são editadas nem excluídas (RN-05).
 * A devolução compara com a retirada, gera cobranças, atualiza o veículo e finaliza o contrato.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class VistoriaService {

    private final ContratoRepository contratoRepository;
    private final VistoriaRepository vistoriaRepository;
    private final VistoriaFotoRepository vistoriaFotoRepository;
    private final CobrancaRepository cobrancaRepository;
    private final VeiculoRepository veiculoRepository;
    private final FilialService filialService;
    private final ArquivoService arquivoService;
    private final CobrancaProperties cobrancaProperties;
    private final Mapeador mapeador;

    public VistoriaResultadoResponse registrar(VistoriaRequest r) {
        Contrato contrato = contratoRepository.findById(r.contratoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Contrato não encontrado."));
        if (contrato.getStatus() != StatusContrato.ATIVO) {
            throw new RegraNegocioException("Só é possível registrar vistoria em contrato ativo. Situação atual: "
                    + contrato.getStatus() + ".");
        }
        for (String url : r.fotos()) {
            if (!arquivoService.urlValida(url)) {
                throw new RegraNegocioException("Foto inválida ou não enviada: " + url);
            }
        }
        return r.tipo() == TipoVistoria.RETIRADA ? retirada(contrato, r) : devolucao(contrato, r);
    }

    private VistoriaResultadoResponse retirada(Contrato contrato, VistoriaRequest r) {
        Veiculo veiculo = contrato.getVeiculo();
        if (veiculo.getStatusDisponibilidade() == StatusDisponibilidade.EM_MANUTENCAO) {
            throw new RegraNegocioException("O veículo " + veiculo.getPlaca() + " está em manutenção.");
        }
        if (veiculo.getStatusDisponibilidade() == StatusDisponibilidade.ALUGADO && contrato.getDataRetirada() == null) {
            throw new RegraNegocioException("O veículo " + veiculo.getPlaca()
                    + " ainda consta como alugado em outro contrato. Registre a devolução anterior primeiro.");
        }
        LocalDateTime agora = LocalDateTime.now();
        Vistoria v = salvarVistoria(contrato, r, agora, null);
        List<String> fotos = salvarFotos(v, r.fotos(), agora);

        if (contrato.getDataRetirada() == null) {
            contrato.setDataRetirada(agora);
        }
        veiculo.setStatusDisponibilidade(StatusDisponibilidade.ALUGADO);
        contratoRepository.save(contrato);
        veiculoRepository.save(veiculo);
        return new VistoriaResultadoResponse(mapeador.vistoria(v, fotos), List.of(), List.of(),
                veiculo.getStatusDisponibilidade(), contrato.getStatus());
    }

    private VistoriaResultadoResponse devolucao(Contrato contrato, VistoriaRequest r) {
        String semRetirada = "A devolução exige uma vistoria de retirada registrada antes.";
        if (contrato.getDataRetirada() == null) {
            throw new RegraNegocioException(semRetirada);
        }
        Vistoria retirada = vistoriaRepository
                .findFirstByContratoIdAndTipoOrderByDataHoraDesc(contrato.getId(), TipoVistoria.RETIRADA)
                .orElseThrow(() -> new RegraNegocioException(semRetirada));
        if (r.filialDevolucaoEfetivaId() == null) {
            throw new RegraNegocioException("Informe a filial em que o veículo foi efetivamente devolvido.");
        }
        Filial efetiva = filialService.buscarAtiva(r.filialDevolucaoEfetivaId());

        Orcamento orcamento = contrato.getOrcamento();
        long diarias = CalculoOrcamento.quantidadeDiarias(orcamento.getPeriodoInicio(), orcamento.getPeriodoFim());
        List<Divergencia> divergencias;
        try {
            divergencias = ComparadorVistorias.comparar(
                    new DadosVistoria(retirada.getQuilometragem(), retirada.getNivelCombustivel(), retirada.getObservacoesAvarias()),
                    new DadosVistoria(r.quilometragem(), r.nivelCombustivel(), r.observacoesAvarias()),
                    diarias,
                    new Parametros(cobrancaProperties.franquiaKmPorDiaria(), cobrancaProperties.valorKmExcedente(),
                            cobrancaProperties.valorQuartoTanque()));
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException(e.getMessage());
        }

        LocalDateTime agora = LocalDateTime.now();
        Vistoria v = salvarVistoria(contrato, r, agora, efetiva);
        List<String> fotos = salvarFotos(v, r.fotos(), agora);

        List<CobrancaAdicional> cobrancas = new ArrayList<>();
        for (Divergencia d : divergencias) {
            CobrancaAdicional c = new CobrancaAdicional();
            c.setContrato(contrato);
            c.setVistoria(v);
            c.setTipoDivergencia(d.tipo());
            c.setDataGeracao(agora);
            if (d.tipo() == TipoDivergencia.AVARIA) {
                c.setStatus(StatusCobranca.PENDENTE_AVALIACAO); // valor depende de avaliação humana (RN-08)
                c.setValor(null);
            } else if (d.valor() != null) {
                c.setStatus(StatusCobranca.GERADA);
                c.setValor(d.valor());
            } else {
                continue; // divergência sem valor parametrizado: apenas apontada, sem cobrança
            }
            cobrancas.add(cobrancaRepository.save(c));
        }

        boolean avaria = divergencias.stream().anyMatch(d -> d.tipo() == TipoDivergencia.AVARIA);
        Veiculo veiculo = contrato.getVeiculo();
        veiculo.setFilial(efetiva); // a lotação passa a ser a filial efetiva, mesmo se diferente da prevista
        veiculo.setStatusDisponibilidade(avaria ? StatusDisponibilidade.EM_MANUTENCAO : StatusDisponibilidade.DISPONIVEL);
        contrato.setStatus(StatusContrato.FINALIZADO);
        veiculoRepository.save(veiculo);
        contratoRepository.save(contrato);

        List<DivergenciaResponse> divergenciasDto = divergencias.stream()
                .map(d -> new DivergenciaResponse(d.tipo(), d.descricao(), d.valor(),
                        d.tipo() == TipoDivergencia.AVARIA || d.valor() != null))
                .toList();
        return new VistoriaResultadoResponse(mapeador.vistoria(v, fotos), divergenciasDto,
                cobrancas.stream().map(mapeador::cobranca).toList(),
                veiculo.getStatusDisponibilidade(), contrato.getStatus());
    }

    @Transactional(readOnly = true)
    public List<VistoriaResponse> listarPorContrato(Long contratoId) {
        return vistoriaRepository.findByContratoIdOrderByDataHoraAsc(contratoId).stream()
                .map(v -> mapeador.vistoria(v, urlsDasFotos(v.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public VistoriaResponse obter(Long id) {
        Vistoria v = vistoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Vistoria não encontrada."));
        return mapeador.vistoria(v, urlsDasFotos(v.getId()));
    }

    private Vistoria salvarVistoria(Contrato contrato, VistoriaRequest r, LocalDateTime agora, Filial efetiva) {
        Vistoria v = new Vistoria();
        v.setContrato(contrato);
        v.setTipo(r.tipo());
        v.setDataHora(agora);
        v.setQuilometragem(r.quilometragem());
        v.setNivelCombustivel(r.nivelCombustivel());
        v.setObservacoesAvarias(r.observacoesAvarias() == null || r.observacoesAvarias().isBlank()
                ? null : r.observacoesAvarias().trim());
        v.setFilialDevolucaoEfetiva(efetiva);
        return vistoriaRepository.save(v);
    }

    private List<String> salvarFotos(Vistoria vistoria, List<String> urls, LocalDateTime agora) {
        List<String> salvas = new ArrayList<>();
        for (String url : urls) {
            VistoriaFoto foto = new VistoriaFoto();
            foto.setVistoria(vistoria);
            foto.setUrlArquivo(url);
            foto.setDataUpload(agora);
            vistoriaFotoRepository.save(foto);
            salvas.add(url);
        }
        return salvas;
    }

    private List<String> urlsDasFotos(Long vistoriaId) {
        return vistoriaFotoRepository.findByVistoriaIdOrderById(vistoriaId).stream()
                .map(VistoriaFoto::getUrlArquivo).toList();
    }
}

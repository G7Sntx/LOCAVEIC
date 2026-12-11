package com.locaveic.service;

import java.util.List;

import org.springframework.stereotype.Component;

import com.locaveic.dto.*;
import com.locaveic.model.*;
import com.locaveic.service.regra.AvaliadorElegibilidade;
import com.locaveic.service.regra.AvaliadorElegibilidade.DadosCondutor;
import com.locaveic.service.regra.AvaliadorElegibilidade.DadosParametro;
import com.locaveic.service.regra.CalculoOrcamento;

/** Conversão entidade -> DTO de resposta. Concentra os nomes derivados (cliente, filial, placa...). */
@Component
public class Mapeador {

    public UsuarioResponse usuario(Usuario u) {
        Filial f = u.getFilial();
        return new UsuarioResponse(u.getId(), u.getNome(), u.getLogin(), u.getPerfil(),
                f == null ? null : f.getId(), f == null ? null : f.getNome(), u.isAtivo());
    }

    public FilialResponse filial(Filial f) {
        return new FilialResponse(f.getId(), f.getNome(), f.getEndereco(), f.getCidade(), f.isAtivo());
    }

    public VeiculoResponse veiculo(Veiculo v) {
        return new VeiculoResponse(v.getId(), v.getFilial().getId(), v.getFilial().getNome(), v.getPlaca(),
                v.getModelo(), v.getCategoria(), v.getStatusDisponibilidade());
    }

    public ClienteResponse cliente(Cliente c) {
        return new ClienteResponse(c.getId(), c.getNome(), c.getDocumento(), c.getTelefone(), c.getEmail());
    }

    public CondutorResponse condutor(Condutor c) {
        return new CondutorResponse(c.getId(), c.getCliente().getId(), c.getCliente().getNome(), c.getNome(),
                c.getCategoriaCnh(), c.getNumeroRegistroCnh(), c.getDataValidadeCnh(),
                c.getDataPrimeiraHabilitacao(), c.getDataNascimento());
    }

    public TarifaResponse tarifa(TarifaLocacao t) {
        return new TarifaResponse(t.getId(), t.getCategoriaVeiculo(), t.getValorDiaria(),
                t.getVigenciaInicio(), t.getVigenciaFim(), t.isAtivo());
    }

    public ParametroResponse parametro(ParametroElegibilidade p) {
        return new ParametroResponse(p.getId(), p.getCategoriaVeiculo(), p.getCategoriaCnhExigida(),
                p.getIdadeMinima(), p.getTempoMinimoHabilitacaoMeses(), p.isAtivo(), p.getDataAtualizacao());
    }

    /**
     * Os motivos de reprovação são recalculados com o parâmetro aplicado e a data de emissão,
     * pois a avaliação é determinística e parâmetros antigos nunca são alterados.
     */
    public OrcamentoResponse orcamento(Orcamento o, Long contratoId) {
        Condutor c = o.getCondutor();
        List<String> motivos = List.of();
        if (o.getResultadoElegibilidade() == ResultadoElegibilidade.REPROVADO) {
            motivos = AvaliadorElegibilidade.avaliar(dadosCondutor(c), dadosParametro(o.getParametroAplicado()),
                    o.getDataEmissao().toLocalDate()).motivos();
        }
        return new OrcamentoResponse(o.getId(), c.getId(), c.getNome(), c.getCliente().getId(), c.getCliente().getNome(),
                o.getFilialRetirada().getId(), o.getFilialRetirada().getNome(),
                o.getFilialDevolucao().getId(), o.getFilialDevolucao().getNome(),
                o.getCategoriaVeiculo(), o.getPeriodoInicio(), o.getPeriodoFim(),
                CalculoOrcamento.quantidadeDiarias(o.getPeriodoInicio(), o.getPeriodoFim()),
                o.getValorDiariaAplicada(), o.getValorEstimado(), o.getResultadoElegibilidade(), motivos,
                o.isExigeSeguroCaucao(), o.getStatus(), o.getHistoricoDeclarado(),
                o.getDataEmissao(), o.getDataValidade(), contratoId);
    }

    public ContratoResponse contrato(Contrato c) {
        Orcamento o = c.getOrcamento();
        Condutor cond = o.getCondutor();
        return new ContratoResponse(c.getId(), o.getId(), cond.getCliente().getId(), cond.getCliente().getNome(),
                cond.getId(), cond.getNome(), c.getVeiculo().getId(), c.getVeiculo().getPlaca(),
                c.getVeiculo().getModelo(), o.getCategoriaVeiculo(),
                c.getFilialRetirada().getId(), c.getFilialRetirada().getNome(),
                c.getFilialDevolucao().getId(), c.getFilialDevolucao().getNome(),
                o.getPeriodoInicio(), o.getPeriodoFim(), c.getDataRetirada(), c.getDataDevolucaoPrevista(),
                c.getValorTotal(), c.getStatus(), o.isExigeSeguroCaucao());
    }

    public CobrancaResponse cobranca(CobrancaAdicional c) {
        Usuario aprovador = c.getUsuarioAprovacao();
        return new CobrancaResponse(c.getId(), c.getContrato().getId(), c.getVistoria().getId(),
                c.getContrato().getOrcamento().getCondutor().getCliente().getNome(),
                c.getContrato().getVeiculo().getPlaca(), c.getTipoDivergencia(), c.getValor(),
                c.getDataGeracao(), c.getStatus(),
                aprovador == null ? null : aprovador.getId(), aprovador == null ? null : aprovador.getNome(),
                c.getDataAprovacao());
    }

    public PagamentoResponse pagamento(Pagamento p) {
        Usuario u = p.getUsuarioConfirmacao();
        return new PagamentoResponse(p.getId(), p.getContrato().getId(), p.getValor(), p.getStatus(),
                p.getDataPagamento(), u == null ? null : u.getId(), u == null ? null : u.getNome());
    }

    public VistoriaResponse vistoria(Vistoria v, List<String> fotos) {
        Filial f = v.getFilialDevolucaoEfetiva();
        return new VistoriaResponse(v.getId(), v.getContrato().getId(), v.getTipo(), v.getDataHora(),
                v.getQuilometragem(), v.getNivelCombustivel(), v.getObservacoesAvarias(),
                f == null ? null : f.getId(), f == null ? null : f.getNome(), fotos);
    }

    public static DadosCondutor dadosCondutor(Condutor c) {
        return new DadosCondutor(c.getCategoriaCnh(), c.getDataValidadeCnh(),
                c.getDataPrimeiraHabilitacao(), c.getDataNascimento());
    }

    public static DadosParametro dadosParametro(ParametroElegibilidade p) {
        return new DadosParametro(p.getCategoriaCnhExigida(), p.getIdadeMinima(), p.getTempoMinimoHabilitacaoMeses());
    }
}

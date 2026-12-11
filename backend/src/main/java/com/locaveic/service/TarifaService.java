package com.locaveic.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.TarifaRequest;
import com.locaveic.dto.TarifaResponse;
import com.locaveic.exception.ConflitoException;
import com.locaveic.exception.RecursoNaoEncontradoException;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.TarifaLocacao;
import com.locaveic.repository.TarifaRepository;

import lombok.RequiredArgsConstructor;

/** Tarifas de locação por categoria, sem vigências ativas sobrepostas (Tarifas e Parâmetros.RF-05). */
@Service
@RequiredArgsConstructor
@Transactional
public class TarifaService {

    private final TarifaRepository tarifaRepository;
    private final Mapeador mapeador;

    @Transactional(readOnly = true)
    public List<TarifaResponse> listar() {
        return tarifaRepository.findAllByOrderByCategoriaVeiculoAscVigenciaInicioDesc().stream()
                .map(mapeador::tarifa).toList();
    }

    public TarifaResponse criar(TarifaRequest r) {
        TarifaLocacao t = new TarifaLocacao();
        t.setAtivo(true);
        preencher(t, r);
        validarVigencia(t, 0L);
        return mapeador.tarifa(tarifaRepository.save(t));
    }

    public TarifaResponse atualizar(Long id, TarifaRequest r) {
        TarifaLocacao t = buscar(id);
        preencher(t, r);
        if (t.isAtivo()) {
            validarVigencia(t, t.getId());
        }
        return mapeador.tarifa(tarifaRepository.save(t));
    }

    public TarifaResponse definirAtivo(Long id, boolean ativo) {
        TarifaLocacao t = buscar(id);
        if (ativo) {
            validarVigencia(t, t.getId());
        }
        t.setAtivo(ativo);
        return mapeador.tarifa(tarifaRepository.save(t));
    }

    private TarifaLocacao buscar(Long id) {
        return tarifaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarifa não encontrada."));
    }

    private void preencher(TarifaLocacao t, TarifaRequest r) {
        if (!r.vigenciaFim().isAfter(r.vigenciaInicio())) {
            throw new RegraNegocioException("O fim da vigência deve ser posterior ao início.");
        }
        t.setCategoriaVeiculo(r.categoriaVeiculo().trim().toUpperCase(Locale.ROOT));
        t.setValorDiaria(r.valorDiaria());
        t.setVigenciaInicio(r.vigenciaInicio());
        t.setVigenciaFim(r.vigenciaFim());
    }

    private void validarVigencia(TarifaLocacao t, Long ignorarId) {
        long sobrepostas = tarifaRepository.contarSobreposicoes(t.getCategoriaVeiculo(),
                t.getVigenciaInicio(), t.getVigenciaFim(), ignorarId);
        if (sobrepostas > 0) {
            throw new ConflitoException("Já existe tarifa ativa para a categoria " + t.getCategoriaVeiculo()
                    + " com vigência sobreposta a este período.");
        }
    }
}

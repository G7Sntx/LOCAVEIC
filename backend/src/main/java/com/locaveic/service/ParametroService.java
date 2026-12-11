package com.locaveic.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.ParametroRequest;
import com.locaveic.dto.ParametroResponse;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.ParametroElegibilidade;
import com.locaveic.repository.ParametroRepository;
import com.locaveic.service.regra.CategoriaCnh;

import lombok.RequiredArgsConstructor;

/**
 * Parâmetros de elegibilidade (Tarifas e Parâmetros.RF-06). Cada alteração cria uma nova versão ativa e
 * desativa a anterior, preservando o histórico das avaliações já realizadas.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ParametroService {

    private final ParametroRepository parametroRepository;
    private final Mapeador mapeador;

    @Transactional(readOnly = true)
    public List<ParametroResponse> listar() {
        return parametroRepository.findAllByOrderByCategoriaVeiculoAscDataAtualizacaoDesc().stream()
                .map(mapeador::parametro).toList();
    }

    public ParametroResponse criarNovaVersao(ParametroRequest r) {
        if (!CategoriaCnh.valida(r.categoriaCnhExigida())) {
            throw new RegraNegocioException("Categoria da CNH exigida inválida. Use A, B, C, D, E ou combinações como AB.");
        }
        String categoria = r.categoriaVeiculo().trim().toUpperCase(Locale.ROOT);
        for (ParametroElegibilidade anterior : parametroRepository.ativosDaCategoria(categoria)) {
            anterior.setAtivo(false);
            parametroRepository.save(anterior);
        }
        ParametroElegibilidade p = new ParametroElegibilidade();
        p.setCategoriaVeiculo(categoria);
        p.setCategoriaCnhExigida(CategoriaCnh.normalizar(r.categoriaCnhExigida()));
        p.setIdadeMinima(r.idadeMinima());
        p.setTempoMinimoHabilitacaoMeses(r.tempoMinimoHabilitacaoMeses());
        p.setAtivo(true);
        p.setDataAtualizacao(LocalDateTime.now());
        return mapeador.parametro(parametroRepository.save(p));
    }
}

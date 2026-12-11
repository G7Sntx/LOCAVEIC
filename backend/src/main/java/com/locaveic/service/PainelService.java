package com.locaveic.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.locaveic.dto.PainelResponse;
import com.locaveic.exception.RegraNegocioException;
import com.locaveic.model.StatusDisponibilidade;
import com.locaveic.repository.PagamentoRepository;
import com.locaveic.repository.VeiculoRepository;

import lombok.RequiredArgsConstructor;

/** Indicadores do painel por unidade e período (Financeiro e Indicadores.RF-01). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PainelService {

    private final VeiculoRepository veiculoRepository;
    private final PagamentoRepository pagamentoRepository;
    private final FilialService filialService;

    /** Sem período informado, usa do primeiro dia do mês até hoje. Sem filial, consolida todas as unidades. */
    public PainelResponse consolidar(Long filialId, LocalDate inicio, LocalDate fim) {
        LocalDate hoje = LocalDate.now();
        LocalDate de = inicio != null ? inicio : hoje.withDayOfMonth(1);
        LocalDate ate = fim != null ? fim : hoje;
        if (ate.isBefore(de)) {
            throw new RegraNegocioException("O período final não pode ser anterior ao inicial.");
        }
        if (filialId != null) {
            filialService.buscar(filialId);
        }

        long total = filialId == null ? veiculoRepository.count() : veiculoRepository.countByFilialId(filialId);
        long disponiveis = contar(filialId, StatusDisponibilidade.DISPONIVEL);
        long alugados = contar(filialId, StatusDisponibilidade.ALUGADO);
        long manutencao = contar(filialId, StatusDisponibilidade.EM_MANUTENCAO);
        BigDecimal ocupacao = total == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(alugados * 100).divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP);

        BigDecimal faturamento = filialId == null
                ? pagamentoRepository.faturamento(de.atStartOfDay(), ate.atTime(23, 59, 59))
                : pagamentoRepository.faturamentoDaFilial(filialId, de.atStartOfDay(), ate.atTime(23, 59, 59));
        return new PainelResponse(filialId, de, ate, total, disponiveis, alugados, manutencao, ocupacao,
                faturamento == null ? BigDecimal.ZERO : faturamento);
    }

    private long contar(Long filialId, StatusDisponibilidade status) {
        return filialId == null ? veiculoRepository.countByStatusDisponibilidade(status)
                : veiculoRepository.countByFilialIdAndStatusDisponibilidade(filialId, status);
    }
}

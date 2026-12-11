package com.locaveic.service.regra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import com.locaveic.model.NivelCombustivel;
import com.locaveic.model.TipoDivergencia;

/**
 * Compara a vistoria de devolução com a de retirada (RF-03 de Vistoria, RN-08).
 * Quilometragem e combustível geram valor quando parametrizados; avaria nunca tem valor automático.
 */
public final class ComparadorVistorias {

    private ComparadorVistorias() {
    }

    public record DadosVistoria(int quilometragem, NivelCombustivel combustivel, String observacoesAvarias) {
    }

    /** franquia em km por diária e valores unitários; zero desativa a cobrança correspondente. */
    public record Parametros(int franquiaKmPorDiaria, BigDecimal valorKmExcedente, BigDecimal valorQuartoTanque) {
    }

    /** {@code valor} é nulo quando a divergência não gera cobrança automática. */
    public record Divergencia(TipoDivergencia tipo, String descricao, BigDecimal valor) {
    }

    public static List<Divergencia> comparar(DadosVistoria retirada, DadosVistoria devolucao,
                                             long diarias, Parametros parametros) {
        if (devolucao.quilometragem() < retirada.quilometragem()) {
            throw new IllegalArgumentException(
                    "A quilometragem da devolução não pode ser menor que a da retirada.");
        }
        List<Divergencia> resultado = new ArrayList<>();

        // Quilometragem excedente além da franquia contratada
        long rodados = (long) devolucao.quilometragem() - retirada.quilometragem();
        long franquia = (long) parametros.franquiaKmPorDiaria() * diarias;
        long excedente = rodados - franquia;
        if (excedente > 0) {
            BigDecimal valor = parametros.franquiaKmPorDiaria() > 0 && positivo(parametros.valorKmExcedente())
                    ? parametros.valorKmExcedente().multiply(BigDecimal.valueOf(excedente)).setScale(2, RoundingMode.HALF_UP)
                    : null;
            resultado.add(new Divergencia(TipoDivergencia.KM_EXCEDENTE,
                    excedente + " km acima da franquia de " + franquia + " km (" + rodados + " km rodados).", valor));
        }

        // Combustível devolvido abaixo do nível retirado
        int faltantes = retirada.combustivel().getQuartos() - devolucao.combustivel().getQuartos();
        if (faltantes > 0) {
            BigDecimal valor = positivo(parametros.valorQuartoTanque())
                    ? parametros.valorQuartoTanque().multiply(BigDecimal.valueOf(faltantes)).setScale(2, RoundingMode.HALF_UP)
                    : null;
            resultado.add(new Divergencia(TipoDivergencia.COMBUSTIVEL,
                    faltantes + "/4 de tanque a menos que na retirada.", valor));
        }

        // Avaria: observação nova (preenchida e diferente da registrada na retirada). O valor depende de avaliação humana.
        String obsDevolucao = normalizar(devolucao.observacoesAvarias());
        if (!obsDevolucao.isEmpty() && !obsDevolucao.equals(normalizar(retirada.observacoesAvarias()))) {
            resultado.add(new Divergencia(TipoDivergencia.AVARIA,
                    "Avaria registrada na devolução: " + devolucao.observacoesAvarias().trim(), null));
        }
        return resultado;
    }

    private static boolean positivo(BigDecimal valor) {
        return valor != null && valor.signum() > 0;
    }

    private static String normalizar(String texto) {
        return texto == null ? "" : texto.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}

package com.locaveic.service.regra;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Avaliação de elegibilidade do condutor (RN-01, RF-02) e classificação de maior risco (RN-10, RF-03).
 * A idade e o tempo de habilitação são calculados na data da avaliação e nunca armazenados.
 */
public final class AvaliadorElegibilidade {

    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int ANOS_MAIOR_RISCO = 5;

    private AvaliadorElegibilidade() {
    }

    public record DadosCondutor(String categoriaCnh, LocalDate validadeCnh,
                                LocalDate primeiraHabilitacao, LocalDate nascimento) {
    }

    public record DadosParametro(String categoriaCnhExigida, int idadeMinima, int tempoMinimoMeses) {
    }

    public record Resultado(boolean aprovado, boolean maiorRisco, int idade, long mesesHabilitacao,
                            List<String> motivos) {
    }

    public static Resultado avaliar(DadosCondutor condutor, DadosParametro parametro, LocalDate dataAvaliacao) {
        List<String> motivos = new ArrayList<>();

        if (condutor.validadeCnh().isBefore(dataAvaliacao)) {
            motivos.add("CNH vencida em " + condutor.validadeCnh().format(BR)
                    + " (avaliação em " + dataAvaliacao.format(BR) + ").");
        }
        if (!CategoriaCnh.atende(condutor.categoriaCnh(), parametro.categoriaCnhExigida())) {
            motivos.add("Categoria da CNH (" + CategoriaCnh.normalizar(condutor.categoriaCnh())
                    + ") não atende à categoria exigida (" + CategoriaCnh.normalizar(parametro.categoriaCnhExigida()) + ").");
        }

        int idade = Period.between(condutor.nascimento(), dataAvaliacao).getYears();
        if (idade < parametro.idadeMinima()) {
            motivos.add("Idade de " + idade + " anos é inferior à mínima exigida (" + parametro.idadeMinima() + " anos).");
        }

        long meses = ChronoUnit.MONTHS.between(condutor.primeiraHabilitacao(), dataAvaliacao);
        if (meses < parametro.tempoMinimoMeses()) {
            motivos.add("Tempo de habilitação de " + Math.max(meses, 0)
                    + " meses é inferior ao mínimo exigido (" + parametro.tempoMinimoMeses() + " meses).");
        }

        // Maior risco: até 5 anos de habilitação, inclusive. Não reprova automaticamente.
        boolean maiorRisco = !dataAvaliacao.isAfter(condutor.primeiraHabilitacao().plusYears(ANOS_MAIOR_RISCO));
        return new Resultado(motivos.isEmpty(), maiorRisco, idade, meses, List.copyOf(motivos));
    }
}

package com.locaveic.service.regra;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/**
 * Compatibilidade entre a categoria da CNH do condutor e a categoria exigida para o veículo.
 * Uma categoria superior habilita as inferiores (C inclui B, D inclui B e C, E inclui B, C e D);
 * categorias combinadas (AB, AC...) somam as letras.
 */
public final class CategoriaCnh {

    private enum Letra { A, B, C, D, E }

    private CategoriaCnh() {
    }

    /** Verdadeiro se o texto é uma categoria válida (A, B, C, D, E ou combinação como AB). */
    public static boolean valida(String categoria) {
        return letras(categoria) != null;
    }

    /** Verdadeiro se quem possui {@code habilitacao} pode dirigir veículo que exige {@code exigida}. */
    public static boolean atende(String habilitacao, String exigida) {
        Set<Letra> possui = letras(habilitacao);
        Set<Letra> precisa = letras(exigida);
        if (possui == null || precisa == null) {
            return false;
        }
        Set<Letra> cobertas = EnumSet.noneOf(Letra.class);
        for (Letra l : possui) {
            cobertas.addAll(cobertura(l));
        }
        return cobertas.containsAll(precisa);
    }

    public static String normalizar(String categoria) {
        return categoria == null ? null : categoria.trim().toUpperCase(Locale.ROOT);
    }

    private static Set<Letra> cobertura(Letra letra) {
        return switch (letra) {
            case A -> EnumSet.of(Letra.A);
            case B -> EnumSet.of(Letra.B);
            case C -> EnumSet.of(Letra.B, Letra.C);
            case D -> EnumSet.of(Letra.B, Letra.C, Letra.D);
            case E -> EnumSet.of(Letra.B, Letra.C, Letra.D, Letra.E);
        };
    }

    private static Set<Letra> letras(String categoria) {
        String c = normalizar(categoria);
        if (c == null || c.isEmpty() || c.length() > 5) {
            return null;
        }
        Set<Letra> resultado = EnumSet.noneOf(Letra.class);
        for (char ch : c.toCharArray()) {
            try {
                resultado.add(Letra.valueOf(String.valueOf(ch)));
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        return resultado;
    }
}

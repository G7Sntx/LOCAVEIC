package com.locaveic.regra;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.locaveic.service.regra.CategoriaCnh;

class CategoriaCnhTest {

    @Test
    void categoriaSuperiorHabilitaInferiores() {
        assertTrue(CategoriaCnh.atende("B", "B"));
        assertTrue(CategoriaCnh.atende("C", "B"));
        assertTrue(CategoriaCnh.atende("D", "C"));
        assertTrue(CategoriaCnh.atende("e", "d"));
    }

    @Test
    void categoriaInferiorNaoHabilitaSuperior() {
        assertFalse(CategoriaCnh.atende("B", "C"));
        assertFalse(CategoriaCnh.atende("A", "B"));
        assertFalse(CategoriaCnh.atende("B", "A"));
    }

    @Test
    void categoriasCombinadasSomamAsLetras() {
        assertTrue(CategoriaCnh.atende("AB", "A"));
        assertTrue(CategoriaCnh.atende("AB", "B"));
        assertTrue(CategoriaCnh.atende("AC", "B"));
        assertFalse(CategoriaCnh.atende("B", "AB"));
    }

    @Test
    void categoriaInvalidaNaoAtende() {
        assertFalse(CategoriaCnh.valida("X"));
        assertFalse(CategoriaCnh.valida(""));
        assertFalse(CategoriaCnh.atende("Z", "B"));
        assertTrue(CategoriaCnh.valida("ab"));
    }
}

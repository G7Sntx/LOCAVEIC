package com.locaveic.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.locaveic.dto.FinanceiroContratoResponse;
import com.locaveic.service.FinanceiroService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/financeiro")
@RequiredArgsConstructor
public class FinanceiroController {

    private final FinanceiroService financeiroService;

    @GetMapping("/contratos")
    public List<FinanceiroContratoResponse> listar(@RequestParam(name = "cliente_id", required = false) Long clienteId) {
        return financeiroService.listar(clienteId);
    }

    @GetMapping("/contratos/{id}")
    public FinanceiroContratoResponse obter(@PathVariable Long id) {
        return financeiroService.obter(id);
    }
}

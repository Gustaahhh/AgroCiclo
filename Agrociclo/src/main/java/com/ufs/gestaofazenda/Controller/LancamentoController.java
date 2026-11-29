package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.LancamentoDTO;
import com.ufs.gestaofazenda.Service.LancamentoService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/lancamentos", "/lancamentos"})
@RequiredArgsConstructor
public class LancamentoController {
    private final LancamentoService lancamentoService;

    @PostMapping
    public ResponseEntity<LancamentoDTO.Response> cadastrar(
            @Valid @RequestBody LancamentoDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lancamentoService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<LancamentoDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(lancamentoService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LancamentoDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(lancamentoService.buscarPorId(id));
    }

    @GetMapping("/dados-venda")
    public ResponseEntity<LancamentoService.DadosVenda> dadosVenda(
            @RequestParam(required=false) Long codProducaoColheita, @RequestParam(required=false) Long codProducaoPecuaria,
            @RequestParam java.time.LocalDate dtaOperacao) {
        return ResponseEntity.ok(lancamentoService.dadosVenda(codProducaoColheita,codProducaoPecuaria,dtaOperacao));
    }

    @GetMapping("/aviso-carencia")
    public ResponseEntity<java.util.Map<String,String>> avisoCarencia(
            @RequestParam(required=false) Long codSafra, @RequestParam(required=false) Long codLote,
            @RequestParam java.time.LocalDate dtaOperacao) {
        return ResponseEntity.ok(java.util.Map.of("aviso", lancamentoService.avisoCarencia(codSafra,codLote,dtaOperacao)));
    }
}

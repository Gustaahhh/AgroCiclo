package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.LiquidacaoDTO;
import com.ufs.gestaofazenda.Service.LiquidacaoService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/liquidacoes", "/liquidacoes"})
@RequiredArgsConstructor
public class LiquidacaoController {
    private final LiquidacaoService liquidacaoService;

    @PostMapping
    public ResponseEntity<LiquidacaoDTO.Response> cadastrar(
            @Valid @RequestBody LiquidacaoDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(liquidacaoService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<LiquidacaoDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(liquidacaoService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LiquidacaoDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(liquidacaoService.buscarPorId(id));
    }
}

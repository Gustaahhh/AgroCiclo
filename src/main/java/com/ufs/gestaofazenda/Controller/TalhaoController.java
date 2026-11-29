package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.TalhaoDTO;
import com.ufs.gestaofazenda.Service.TalhaoService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/talhoes", "/talhoes"})
@RequiredArgsConstructor
public class TalhaoController {
    private final TalhaoService talhaoService;

    @PostMapping
    public ResponseEntity<TalhaoDTO.Response> cadastrar(
            @Valid @RequestBody TalhaoDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(talhaoService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<TalhaoDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(talhaoService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TalhaoDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(talhaoService.buscarPorId(id));
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<TalhaoDTO.Response> atualizar(
            @PathVariable Long id, @Valid @RequestBody TalhaoDTO.Request request) {
        return ResponseEntity.ok(talhaoService.atualizar(id, request));
    }

    @PatchMapping("/{id}/{situacao:desativacao|reativacao}")
    public ResponseEntity<Void> alterarSituacao(@PathVariable Long id, @PathVariable String situacao) {
        talhaoService.alterarSituacao(id, "reativacao".equals(situacao));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        talhaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

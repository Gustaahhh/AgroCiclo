package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.PastagemDTO;
import com.ufs.gestaofazenda.Service.PastagemService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/pastagens", "/pastagens"})
@RequiredArgsConstructor
public class PastagemController {
    private final PastagemService pastagemService;

    @PostMapping
    public ResponseEntity<PastagemDTO.Response> cadastrar(
            @Valid @RequestBody PastagemDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pastagemService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<PastagemDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(pastagemService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PastagemDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pastagemService.buscarPorId(id));
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<PastagemDTO.Response> atualizar(
            @PathVariable Long id, @Valid @RequestBody PastagemDTO.Request request) {
        return ResponseEntity.ok(pastagemService.atualizar(id, request));
    }

    @PatchMapping("/{id}/{situacao:desativacao|reativacao}")
    public ResponseEntity<Void> alterarSituacao(@PathVariable Long id, @PathVariable String situacao) {
        pastagemService.alterarSituacao(id, "reativacao".equals(situacao));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        pastagemService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

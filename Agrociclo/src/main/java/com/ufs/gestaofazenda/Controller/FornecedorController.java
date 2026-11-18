package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.FornecedorDTO;
import com.ufs.gestaofazenda.Service.FornecedorService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/fornecedores", "/fornecedores"})
@RequiredArgsConstructor
public class FornecedorController {
    private final FornecedorService fornecedorService;

    @PostMapping
    public ResponseEntity<FornecedorDTO.Response> cadastrar(
            @Valid @RequestBody FornecedorDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fornecedorService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<FornecedorDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(fornecedorService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FornecedorDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(fornecedorService.buscarPorId(id));
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<FornecedorDTO.Response> atualizar(
            @PathVariable Long id, @Valid @RequestBody FornecedorDTO.Request request) {
        return ResponseEntity.ok(fornecedorService.atualizar(id, request));
    }

    @PatchMapping("/{id}/{situacao:desativacao|reativacao}")
    public ResponseEntity<Void> alterarSituacao(@PathVariable Long id, @PathVariable String situacao) {
        fornecedorService.alterarSituacao(id, "reativacao".equals(situacao));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        fornecedorService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.FazendaDTO;
import com.ufs.gestaofazenda.Service.FazendaService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/fazendas", "/fazendas", "/api/propriedades"})
@RequiredArgsConstructor
public class FazendaController {
    private final FazendaService fazendaService;

    @PostMapping
    public ResponseEntity<FazendaDTO.Response> cadastrar(
            @Valid @RequestBody FazendaDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fazendaService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<FazendaDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(fazendaService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FazendaDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(fazendaService.buscarPorId(id));
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<FazendaDTO.Response> atualizar(
            @PathVariable Long id, @Valid @RequestBody FazendaDTO.Request request) {
        return ResponseEntity.ok(fazendaService.atualizar(id, request));
    }

    @PatchMapping("/{id}/{situacao:desativacao|reativacao}")
    public ResponseEntity<Void> alterarSituacao(@PathVariable Long id, @PathVariable String situacao) {
        fazendaService.alterarSituacao(id, "reativacao".equals(situacao));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        fazendaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

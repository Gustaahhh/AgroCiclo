package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.MaquinaDTO;
import com.ufs.gestaofazenda.Service.MaquinaService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/maquinas", "/maquinas"})
@RequiredArgsConstructor
public class MaquinaController {
    private final MaquinaService maquinaService;

    @PostMapping
    public ResponseEntity<MaquinaDTO.Response> cadastrar(
            @Valid @RequestBody MaquinaDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(maquinaService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<MaquinaDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(maquinaService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaquinaDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(maquinaService.buscarPorId(id));
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<MaquinaDTO.Response> atualizar(
            @PathVariable Long id, @Valid @RequestBody MaquinaDTO.Request request) {
        return ResponseEntity.ok(maquinaService.atualizar(id, request));
    }

    @PatchMapping("/{id}/{situacao:desativacao|reativacao}")
    public ResponseEntity<Void> alterarSituacao(@PathVariable Long id, @PathVariable String situacao) {
        maquinaService.alterarSituacao(id, "reativacao".equals(situacao));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        maquinaService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/opcoes")
    public ResponseEntity<List<java.util.Map<String,Object>>> opcoes(
            @RequestParam(defaultValue="0") int pagina, @RequestParam(defaultValue="100") int tamanho) {
        return ResponseEntity.ok(maquinaService.opcoes(pagina,tamanho));
    }
}

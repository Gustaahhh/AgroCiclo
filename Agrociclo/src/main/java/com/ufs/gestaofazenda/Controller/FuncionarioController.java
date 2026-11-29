package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.FuncionarioDTO;
import com.ufs.gestaofazenda.Service.FuncionarioService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/funcionarios", "/funcionarios"})
@RequiredArgsConstructor
public class FuncionarioController {
    private final FuncionarioService funcionarioService;

    @PostMapping
    public ResponseEntity<FuncionarioDTO.Response> cadastrar(
            @Valid @RequestBody FuncionarioDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(funcionarioService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<FuncionarioDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(funcionarioService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FuncionarioDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(funcionarioService.buscarPorId(id));
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<FuncionarioDTO.Response> atualizar(
            @PathVariable Long id, @Valid @RequestBody FuncionarioDTO.Request request) {
        return ResponseEntity.ok(funcionarioService.atualizar(id, request));
    }

    @PatchMapping("/{id}/{situacao:desativacao|reativacao}")
    public ResponseEntity<Void> alterarSituacao(@PathVariable Long id, @PathVariable String situacao) {
        funcionarioService.alterarSituacao(id, "reativacao".equals(situacao));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        funcionarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/opcoes")
    public ResponseEntity<List<java.util.Map<String,Object>>> opcoes(
            @RequestParam(defaultValue="0") int pagina, @RequestParam(defaultValue="100") int tamanho) {
        return ResponseEntity.ok(funcionarioService.opcoes(pagina,tamanho));
    }
}

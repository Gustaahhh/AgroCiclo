package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.ItemEstoqueDTO;
import com.ufs.gestaofazenda.Service.ItemEstoqueService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/estoque/itens", "/estoque/itens"})
@RequiredArgsConstructor
public class ItemEstoqueController {
    private final ItemEstoqueService itemEstoqueService;

    @PostMapping
    public ResponseEntity<ItemEstoqueDTO.Response> cadastrar(
            @Valid @RequestBody ItemEstoqueDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(itemEstoqueService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<ItemEstoqueDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(itemEstoqueService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemEstoqueDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(itemEstoqueService.buscarPorId(id));
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<ItemEstoqueDTO.Response> atualizar(
            @PathVariable Long id, @Valid @RequestBody ItemEstoqueDTO.Request request) {
        return ResponseEntity.ok(itemEstoqueService.atualizar(id, request));
    }

    @PatchMapping("/{id}/{situacao:desativacao|reativacao}")
    public ResponseEntity<Void> alterarSituacao(@PathVariable Long id, @PathVariable String situacao) {
        itemEstoqueService.alterarSituacao(id, "reativacao".equals(situacao));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        itemEstoqueService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

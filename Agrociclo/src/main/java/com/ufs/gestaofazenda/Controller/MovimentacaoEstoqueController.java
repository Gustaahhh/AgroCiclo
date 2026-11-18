package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.MovimentacaoEstoqueDTO;
import com.ufs.gestaofazenda.Service.MovimentacaoEstoqueService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/estoque/movimentacoes", "/estoque/movimentacoes"})
@RequiredArgsConstructor
public class MovimentacaoEstoqueController {
    private final MovimentacaoEstoqueService movimentacaoEstoqueService;

    @PostMapping
    public ResponseEntity<MovimentacaoEstoqueDTO.Response> cadastrar(
            @Valid @RequestBody MovimentacaoEstoqueDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movimentacaoEstoqueService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<MovimentacaoEstoqueDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(movimentacaoEstoqueService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimentacaoEstoqueDTO.Response> buscarPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(movimentacaoEstoqueService.buscarPorId(id));
    }
}

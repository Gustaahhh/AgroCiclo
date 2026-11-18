package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.PartidaEstoqueDTO;
import com.ufs.gestaofazenda.Service.PartidaEstoqueService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/estoque/partidas", "/estoque/partidas"})
@RequiredArgsConstructor
public class PartidaEstoqueController {
    private final PartidaEstoqueService partidaEstoqueService;

    @PostMapping
    public ResponseEntity<PartidaEstoqueDTO.Response> cadastrar(
            @Valid @RequestBody PartidaEstoqueDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(partidaEstoqueService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<PartidaEstoqueDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(partidaEstoqueService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PartidaEstoqueDTO.Response> buscarPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(partidaEstoqueService.buscarPorId(id));
    }
}

package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.UsoMaquinaDTO;
import com.ufs.gestaofazenda.Service.UsoMaquinaService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/usos-maquina", "/usos-maquina"})
@RequiredArgsConstructor
public class UsoMaquinaController {
    private final UsoMaquinaService usoMaquinaService;

    @PostMapping
    public ResponseEntity<UsoMaquinaDTO.Response> cadastrar(
            @Valid @RequestBody UsoMaquinaDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usoMaquinaService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<UsoMaquinaDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(usoMaquinaService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsoMaquinaDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usoMaquinaService.buscarPorId(id));
    }
}

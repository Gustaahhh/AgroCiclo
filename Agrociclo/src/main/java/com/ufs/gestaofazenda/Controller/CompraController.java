package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.CompraDTO;
import com.ufs.gestaofazenda.Service.CompraService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/compras", "/compras"})
@RequiredArgsConstructor
public class CompraController {
    private final CompraService compraService;

    @PostMapping
    public ResponseEntity<CompraDTO.Response> cadastrar(
            @Valid @RequestBody CompraDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(compraService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<CompraDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(compraService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompraDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(compraService.buscarPorId(id));
    }
}

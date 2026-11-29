package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.ProducaoColheitaDTO;
import com.ufs.gestaofazenda.Service.ProducaoColheitaService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/producoes-colheita", "/producoes-colheita"})
@RequiredArgsConstructor
public class ProducaoColheitaController {
    private final ProducaoColheitaService producaoColheitaService;

    @PostMapping
    public ResponseEntity<ProducaoColheitaDTO.Response> cadastrar(
            @Valid @RequestBody ProducaoColheitaDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(producaoColheitaService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<ProducaoColheitaDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(producaoColheitaService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProducaoColheitaDTO.Response> buscarPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(producaoColheitaService.buscarPorId(id));
    }
}

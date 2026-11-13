package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.LoteDTO;
import com.ufs.gestaofazenda.Service.LoteService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/lotes", "/lotes"})
@RequiredArgsConstructor
public class LoteController {
    private final LoteService loteService;

    @PostMapping
    public ResponseEntity<LoteDTO.Response> cadastrar(
            @Valid @RequestBody LoteDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loteService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<LoteDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(loteService.listar(pagina, tamanho));
    }

    @PatchMapping("/{id}/reativacao")
    public ResponseEntity<Void> reativar(@PathVariable Long id) {
        loteService.reativar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/encerramento")
    public ResponseEntity<Void> encerrar(@PathVariable Long id) {
        loteService.encerrar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoteDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(loteService.buscarPorId(id));
    }
}

package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.AnimalDTO;
import com.ufs.gestaofazenda.Service.AnimalService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/animais", "/animais"})
@RequiredArgsConstructor
public class AnimalController {
    private final AnimalService animalService;

    @PostMapping
    public ResponseEntity<AnimalDTO.Response> cadastrar(
            @Valid @RequestBody AnimalDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(animalService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<AnimalDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(animalService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnimalDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(animalService.buscarPorId(id));
    }

    @PatchMapping("/{id}/reativacao")
    public ResponseEntity<Void> reativar(@PathVariable Long id) {
        animalService.reativar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/baixa")
    public ResponseEntity<Void> baixar(@PathVariable Long id,
            @Valid @RequestBody AnimalDTO.BaixaRequest request) {
        animalService.baixar(id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/transferencias")
    public ResponseEntity<AnimalDTO.Response> transferir(
            @PathVariable Long id,
            @Valid @RequestBody
                    com.ufs.gestaofazenda.DTO.TransferenciaDTO.Request request) {
        return ResponseEntity.ok(animalService.transferir(id, request));
    }
}

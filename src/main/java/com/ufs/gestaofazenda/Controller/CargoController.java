package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.CargoDTO;
import com.ufs.gestaofazenda.Service.CargoService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/cargos", "/cargos"})
@RequiredArgsConstructor
public class CargoController {
    private final CargoService cargoService;

    @PostMapping
    public ResponseEntity<CargoDTO.Response> cadastrar(
            @Valid @RequestBody CargoDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cargoService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<CargoDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(cargoService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CargoDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(cargoService.buscarPorId(id));
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<CargoDTO.Response> atualizar(
            @PathVariable Long id, @Valid @RequestBody CargoDTO.Request request) {
        return ResponseEntity.ok(cargoService.atualizar(id, request));
    }

    @PatchMapping("/{id}/{situacao:desativacao|reativacao}")
    public ResponseEntity<Void> alterarSituacao(@PathVariable Long id, @PathVariable String situacao) {
        cargoService.alterarSituacao(id, "reativacao".equals(situacao));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        cargoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/opcoes")
    public ResponseEntity<List<java.util.Map<String,Object>>> opcoes(
            @RequestParam(defaultValue="0") int pagina, @RequestParam(defaultValue="100") int tamanho) {
        return ResponseEntity.ok(cargoService.opcoes(pagina,tamanho));
    }
}

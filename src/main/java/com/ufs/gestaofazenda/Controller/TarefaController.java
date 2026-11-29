package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.TarefaDTO;
import com.ufs.gestaofazenda.Service.TarefaService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/tarefas", "/tarefas"})
@RequiredArgsConstructor
public class TarefaController {
    private final TarefaService tarefaService;

    @PostMapping
    public ResponseEntity<TarefaDTO.Response> cadastrar(
            @Valid @RequestBody TarefaDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<TarefaDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(tarefaService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TarefaDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(tarefaService.buscarPorId(id));
    }

    @PostMapping("/{id}/concluir")
    public ResponseEntity<TarefaDTO.Response> concluir(
            @PathVariable Long id,
            @Valid @RequestBody
                    com.ufs.gestaofazenda.DTO.ExecucaoTarefaDTO.Request request) {
        return ResponseEntity.ok(tarefaService.concluir(id, request));
    }
}

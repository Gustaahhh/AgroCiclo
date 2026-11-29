package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.AgendamentoSanitarioDTO;
import com.ufs.gestaofazenda.Service.AgendamentoSanitarioService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/agendamentos-sanitarios", "/agendamentos-sanitarios"})
@RequiredArgsConstructor
public class AgendamentoSanitarioController {
    private final AgendamentoSanitarioService agendamentoSanitarioService;

    @PostMapping
    public ResponseEntity<AgendamentoSanitarioDTO.Response> cadastrar(
            @Valid @RequestBody AgendamentoSanitarioDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(agendamentoSanitarioService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<AgendamentoSanitarioDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(agendamentoSanitarioService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AgendamentoSanitarioDTO.Response> buscarPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(agendamentoSanitarioService.buscarPorId(id));
    }

    @GetMapping("/opcoes")
    public ResponseEntity<List<java.util.Map<String,Object>>> opcoes(
            @RequestParam(defaultValue="0") int pagina, @RequestParam(defaultValue="100") int tamanho) {
        return ResponseEntity.ok(agendamentoSanitarioService.opcoes(pagina,tamanho));
    }
}

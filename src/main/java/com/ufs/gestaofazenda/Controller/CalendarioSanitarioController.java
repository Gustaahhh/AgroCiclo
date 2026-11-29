package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.CalendarioSanitarioDTO;
import com.ufs.gestaofazenda.Service.CalendarioSanitarioService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/calendarios-sanitarios", "/calendarios-sanitarios"})
@RequiredArgsConstructor
public class CalendarioSanitarioController {
    private final CalendarioSanitarioService calendarioSanitarioService;

    @PostMapping
    public ResponseEntity<CalendarioSanitarioDTO.Response> cadastrar(
            @Valid @RequestBody CalendarioSanitarioDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(calendarioSanitarioService.cadastrar(request));
    }

    @GetMapping
    public ResponseEntity<List<CalendarioSanitarioDTO.Response>> listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "100") int tamanho) {
        return ResponseEntity.ok(calendarioSanitarioService.listar(pagina, tamanho));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CalendarioSanitarioDTO.Response> buscarPorId(
            @PathVariable Long id) {
        return ResponseEntity.ok(calendarioSanitarioService.buscarPorId(id));
    }
}

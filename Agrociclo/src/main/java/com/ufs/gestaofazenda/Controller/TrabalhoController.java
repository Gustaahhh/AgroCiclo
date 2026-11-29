package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.*;
import com.ufs.gestaofazenda.Service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController @RequestMapping("/api/trabalhos") @RequiredArgsConstructor
public class TrabalhoController {
    private final TrabalhoService trabalhoService;

    @GetMapping public ResponseEntity<List<TrabalhoDTO.Response>> listar(){return ResponseEntity.ok(trabalhoService.listar());}

    @PostMapping("/relatorios") public ResponseEntity<TrabalhoDTO.Response> relatorio(@Valid @RequestBody TrabalhoDTO.RelatorioRequest req){return ResponseEntity.accepted().body(trabalhoService.solicitarRelatorio(req));}

    @PostMapping("/resumos") public ResponseEntity<TrabalhoDTO.Response> resumo(@Valid @RequestBody TrabalhoDTO.ResumoRequest req){return ResponseEntity.status(HttpStatus.CREATED).body(trabalhoService.consultarResumo(req));}

    @PostMapping("/emails") public ResponseEntity<TrabalhoDTO.Response> email(@Valid @RequestBody TrabalhoDTO.EnvioRequest req){return ResponseEntity.accepted().body(trabalhoService.solicitarEnvio(req));}

    @GetMapping("/{id}") public ResponseEntity<TrabalhoDTO.Response> consultar(@PathVariable Long id){return ResponseEntity.ok(trabalhoService.consultar(id));}

    @GetMapping("/{id}/resumo") public ResponseEntity<TrabalhoDTO.ResumoResponse> resultadoResumo(@PathVariable Long id){return ResponseEntity.ok(trabalhoService.lerResumo(id));}

    @GetMapping("/{id}/relatorio") public ResponseEntity<?> resultadoRelatorio(@PathVariable Long id,@RequestParam(defaultValue="json") String formato){
        var r=trabalhoService.lerRelatorio(id);
        return switch(formato){
            case "json"->ResponseEntity.ok(r.relatorio());
            case "csv"->ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=agrociclo-"+id+".csv").contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).body(r.csv());
            case "pdf"->ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=agrociclo-"+id+".pdf").contentType(MediaType.APPLICATION_PDF).body(r.pdf());
            default->throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Formato inválido.");
        };
    }
}

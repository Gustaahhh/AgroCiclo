package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public class TrabalhoDTO {
    public record RelatorioRequest(@NotBlank String tipo, @NotNull LocalDate dtaInicio,
            @NotNull LocalDate dtaFim, Long codSafra, Long codLote, Long codAnimal, Long codTalhao) {}
    public record ResumoRequest(@NotNull LocalDate dtaInicio, @NotNull LocalDate dtaFim, String categoria) {}
    public record EnvioRequest(@NotNull Long codResumo) {}
    public record ResumoResponse(ResumoRequest filtros, List<AlertaDTO.Response> alertas, String email) {}
    public record RelatorioPronto(RelatorioDTO.Response relatorio, byte[] pdf, byte[] csv) {}
    public record Response(Long trabalhoId, String tipo, String estado, String mensagem, Instant dtaCriacao) {}
}

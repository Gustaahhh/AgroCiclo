package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class VersaoPlanejamentoDTO {
    public record Request(
            @NotNull Long codPlano,
            @NotBlank String operacoes,
            @NotNull LocalDate dtaInicio,
            @NotNull LocalDate dtaFim
    ) {}

    public record Response(
            Long versaoPlanejamentoId,
            Long codFazenda,
            Long codPlano,
            String operacoes,
            LocalDate dtaInicio,
            LocalDate dtaFim,
            Integer versao
    ) {}
}

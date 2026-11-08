package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class SafraDTO {
    public record Request(
            @NotNull Long codTalhao,
            @NotBlank String identificacao,
            @NotBlank String cultura,
            String variedade,
            @NotNull LocalDate dtaInicio,
            LocalDate dtaFimPrevista,
            @NotNull @Positive BigDecimal areaPlantadaHa,
            String observacoes
    ) {}

    public record Response(
            Long safraId,
            Long codFazenda,
            Long codTalhao,
            String identificacao,
            String cultura,
            String variedade,
            LocalDate dtaInicio,
            LocalDate dtaFimPrevista,
            BigDecimal areaPlantadaHa,
            String status,
            String observacoes
    ) {}
}

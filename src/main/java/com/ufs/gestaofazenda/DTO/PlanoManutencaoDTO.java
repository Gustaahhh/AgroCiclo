package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class PlanoManutencaoDTO {
    public record Request(
            @NotNull Long codMaquina,
            @NotBlank String servico,
            @FutureOrPresent LocalDate dtaPrevista,
            @PositiveOrZero BigDecimal limiteMedidor
    ) {}

    public record Response(
            Long planoManutencaoId,
            Long codFazenda,
            Long codMaquina,
            String servico,
            LocalDate dtaPrevista,
            BigDecimal limiteMedidor,
            boolean concluido,
            String unidadeMedidor
    ) {}
}

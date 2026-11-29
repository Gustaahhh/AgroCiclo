package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class ConfiguracaoAlertaDTO {
    public record Request(
            @NotNull @PositiveOrZero Integer diasVacina,
            @NotNull @PositiveOrZero Integer diasValidade,
            @NotNull @PositiveOrZero Integer diasManutencao,
            @NotNull @PositiveOrZero BigDecimal margemHoras,
            @NotNull @PositiveOrZero BigDecimal margemKm
    ) {}

    public record Response(
            Long configuracaoAlertaId,
            Long codFazenda,
            Integer diasVacina,
            Integer diasValidade,
            Integer diasManutencao,
            BigDecimal margemHoras,
            BigDecimal margemKm,
            boolean ativo
    ) {}
}

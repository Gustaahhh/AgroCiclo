package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class UsoMaquinaDTO {
    public record Request(
            @NotNull Long codMaquina,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotNull @PositiveOrZero BigDecimal leitura,
            Long codSafra,
            Long codLote,
            Long codTarefa
    ) {}

    public record Response(
            Long usoMaquinaId,
            Long codFazenda,
            Long codMaquina,
            LocalDate dtaOperacao,
            BigDecimal leitura,
            BigDecimal intervaloUso,
            Long codSafra,
            Long codLote,
            Long codTarefa,
            String unidadeMedidor
    ) {}
}

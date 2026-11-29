package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class AbastecimentoDTO {
    public record Request(
            @NotNull Long codMaquina,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotNull @Positive BigDecimal litros,
            @NotNull @Positive BigDecimal custo,
            @PositiveOrZero BigDecimal leitura,
            @NotBlank String referencia,
            Long codSafra,
            Long codLote,
            Long codTarefa,
            Long codLancamento
    ) {}

    public record Response(
            Long abastecimentoId,
            Long codFazenda,
            Long codMaquina,
            LocalDate dtaOperacao,
            BigDecimal litros,
            BigDecimal custo,
            BigDecimal leitura,
            String referencia,
            Long codSafra,
            Long codLote,
            Long codTarefa,
            Long codLancamento,
            String unidadeMedidor
    ) {}
}

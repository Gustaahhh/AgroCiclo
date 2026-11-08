package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class LancamentoDTO {
    public record Request(
            @NotBlank @Pattern(regexp = "RECEITA|DESPESA") String tipo,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotBlank String descricao,
            @NotBlank String categoria,
            @NotBlank String referencia,
            @NotBlank String emitente,
            @NotNull @Positive BigDecimal valor,
            Long codSafra,
            Long codLote,
            Long codTarefa,
            Long codProducaoColheita,
            Long codProducaoPecuaria,
            String avisoConfirmado
    ) {}

    public record Response(
            Long lancamentoId,
            Long codFazenda,
            String tipo,
            LocalDate dtaOperacao,
            String descricao,
            String categoria,
            String referencia,
            String emitente,
            BigDecimal valor,
            BigDecimal valorLiquidado,
            Long codSafra,
            Long codLote,
            Long codTarefa,
            Long codProducaoColheita,
            Long codProducaoPecuaria,
            String produto,
            boolean compraEstoque,
            String avisoCarencia
    ) {}
}

package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class ManutencaoDTO {
    public record Request(
            @NotNull Long codMaquina,
            Long codPlano,
            @NotBlank @Pattern(regexp = "PREVENTIVA|CORRETIVA") String tipo,
            @NotBlank String servico,
            String pecas,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotNull @PositiveOrZero BigDecimal custo,
            @NotBlank String referencia,
            Long codSafra,
            Long codLote,
            Long codTarefa,
            Long codLancamento
    ) {}

    public record Response(
            Long manutencaoId,
            Long codFazenda,
            Long codMaquina,
            Long codPlano,
            String tipo,
            String servico,
            String pecas,
            LocalDate dtaOperacao,
            BigDecimal custo,
            String referencia,
            Long codSafra,
            Long codLote,
            Long codTarefa,
            Long codLancamento
    ) {}
}

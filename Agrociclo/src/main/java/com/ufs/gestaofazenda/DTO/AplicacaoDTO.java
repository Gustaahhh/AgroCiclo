package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class AplicacaoDTO {
    public record Request(
            @NotNull Long codPartida,
            Long codSafra,
            Long codAnimal,
            Long codLote,
            Long codTarefa,
            Long codManejo,
            Long codAgendamento,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotNull @Positive BigDecimal quantidade,
            @NotBlank String unidade,
            @NotNull Long codResponsavel,
            String dosagem,
            String orientacaoTecnica,
            @PositiveOrZero Integer carenciaDias,
            @NotBlank String referencia
    ) {}

    public record Response(
            Long aplicacaoId,
            Long codFazenda,
            Long codPartida,
            Long codSafra,
            Long codAnimal,
            Long codLote,
            Long codTarefa,
            Long codManejo,
            Long codAgendamento,
            LocalDate dtaOperacao,
            BigDecimal quantidade,
            String unidade,
            Long codResponsavel,
            String dosagem,
            String orientacaoTecnica,
            Integer carenciaDias,
            BigDecimal custo,
            String referencia
    ) {}
}

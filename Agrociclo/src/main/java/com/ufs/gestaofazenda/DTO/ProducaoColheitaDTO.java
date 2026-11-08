package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class ProducaoColheitaDTO {
    public record Request(
            @NotNull Long codSafra,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotNull @PositiveOrZero BigDecimal quantidade,
            @NotBlank String unidade,
            String justificativaPerda,
            boolean parcial
    ) {}

    public record Response(
            Long producaoColheitaId,
            Long codFazenda,
            Long codSafra,
            LocalDate dtaOperacao,
            BigDecimal quantidade,
            String unidade,
            String justificativaPerda,
            boolean parcial
    ) {}
}

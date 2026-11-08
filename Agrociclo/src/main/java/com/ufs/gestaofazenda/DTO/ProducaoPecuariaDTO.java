package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class ProducaoPecuariaDTO {
    public record Request(
            Long codAnimal,
            Long codLote,
            @NotBlank String produto,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotNull @PositiveOrZero BigDecimal quantidade,
            @NotBlank String unidade,
            String destinacao
    ) {}

    public record Response(
            Long producaoPecuariaId,
            Long codFazenda,
            Long codAnimal,
            Long codLote,
            String produto,
            LocalDate dtaOperacao,
            BigDecimal quantidade,
            String unidade,
            String destinacao,
            String avisoCarencia
    ) {}
}

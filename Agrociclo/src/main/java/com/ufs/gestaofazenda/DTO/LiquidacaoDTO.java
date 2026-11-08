package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class LiquidacaoDTO {
    public record Request(
            @NotNull Long codLancamento,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotNull @Positive BigDecimal valor,
            @NotBlank String comprovante
    ) {}

    public record Response(
            Long liquidacaoId,
            Long codFazenda,
            Long codLancamento,
            LocalDate dtaOperacao,
            BigDecimal valor,
            String comprovante
    ) {}
}

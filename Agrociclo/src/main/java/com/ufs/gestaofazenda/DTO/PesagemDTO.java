package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class PesagemDTO {
    public record Request(
            Long codAnimal,
            Long codLote,
            @NotNull @PastOrPresent LocalDate dtaPesagem,
            @NotNull @Positive BigDecimal peso,
            String observacao
    ) {}

    public record Response(
            Long pesagemId,
            Long codFazenda,
            Long codAnimal,
            Long codLote,
            LocalDate dtaPesagem,
            BigDecimal peso,
            String composicao,
            String observacao
    ) {}
}

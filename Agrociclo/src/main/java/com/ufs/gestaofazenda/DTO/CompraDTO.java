package com.ufs.gestaofazenda.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class CompraDTO {
    public record Request(
            @NotNull Long codFornecedor,
            @NotBlank String referencia,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotNull @Positive BigDecimal total,
            @NotEmpty @Valid List<ItemCompraDTO.Request> itens
    ) {}

    public record Response(
            Long compraId,
            Long codFazenda,
            Long codFornecedor,
            String referencia,
            LocalDate dtaOperacao,
            BigDecimal total
    ) {}
}

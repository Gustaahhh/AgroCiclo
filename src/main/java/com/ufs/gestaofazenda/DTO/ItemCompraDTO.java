package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class ItemCompraDTO {
    public record Request(
            Long codCompra,
            @NotNull Long codItem,
            @NotNull @Positive BigDecimal quantidade,
            @NotBlank String unidade,
            @NotNull @Positive BigDecimal valorUnitario,
            String codigoLote,
            LocalDate dtaValidade
    ) {}

    public record Response(
            Long itemCompraId,
            Long codFazenda,
            Long codCompra,
            Long codItem,
            BigDecimal quantidade,
            String unidade,
            BigDecimal valorUnitario,
            String codigoLote,
            LocalDate dtaValidade
    ) {}
}

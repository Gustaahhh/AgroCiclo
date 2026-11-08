package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class PartidaEstoqueDTO {
    public record Request(
            @NotNull Long codItem,
            Long codCompra,
            String codigoLote,
            @NotNull @PastOrPresent LocalDate dtaEntrada,
            LocalDate dtaValidade,
            @NotNull @Positive BigDecimal quantidadeInicial,
            @NotNull @PositiveOrZero BigDecimal valorUnitarioOrigem,
            String referenciaOrigem,
            @NotBlank String unidade
    ) {}

    public record Response(
            Long partidaEstoqueId,
            Long codFazenda,
            Long codItem,
            Long codCompra,
            String codigoLote,
            LocalDate dtaEntrada,
            LocalDate dtaValidade,
            BigDecimal quantidadeInicial,
            BigDecimal quantidadeAtual,
            BigDecimal valorUnitarioOrigem,
            String referenciaOrigem,
            String unidade,
            boolean ativo
    ) {}
}

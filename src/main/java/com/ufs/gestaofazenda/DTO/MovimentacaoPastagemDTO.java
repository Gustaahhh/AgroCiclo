package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class MovimentacaoPastagemDTO {
    public record Request(
            @NotNull Long codLote,
            Long codOrigem,
            @NotNull Long codDestino,
            @NotNull @PastOrPresent LocalDate dtaOperacao
    ) {}

    public record Response(
            Long movimentacaoPastagemId,
            Long codFazenda,
            Long codLote,
            Long codOrigem,
            Long codDestino,
            LocalDate dtaOperacao
    ) {}
}

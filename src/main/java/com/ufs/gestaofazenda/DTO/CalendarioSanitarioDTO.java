package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class CalendarioSanitarioDTO {
    public record Request(
            String especie,
            Long codLote,
            @NotNull Long codProduto,
            @NotBlank String acao,
            @NotBlank String orientacaoTecnica,
            LocalDate dtaPrevista,
            @Positive Integer intervaloDias
    ) {}

    public record Response(
            Long calendarioSanitarioId,
            Long codFazenda,
            String especie,
            Long codLote,
            Long codProduto,
            String acao,
            String orientacaoTecnica,
            LocalDate dtaPrevista,
            Integer intervaloDias
    ) {}
}

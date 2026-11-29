package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class LoteDTO {
    public record Request(
            @NotNull Long codPastagemAtual,
            @NotBlank String identificacao,
            @NotNull @PastOrPresent LocalDate dtaFormacao
    ) {}

    public record Response(
            Long loteId,
            Long codFazenda,
            Long codPastagemAtual,
            String identificacao,
            LocalDate dtaFormacao,
            LocalDate dtaEncerramento,
            boolean ativo
    ) {}
}

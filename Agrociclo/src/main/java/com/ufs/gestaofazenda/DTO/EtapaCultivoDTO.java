package com.ufs.gestaofazenda.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class EtapaCultivoDTO {
    public record Request(
            Long codSafra,
            @Valid SafraDTO.Request novaSafra,
            @NotBlank @Pattern(regexp = "PREPARO|PLANTIO|COLHEITA|ENCERRAMENTO") String etapa,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            String observacoes
    ) {}

    public record Response(
            Long etapaCultivoId,
            Long codFazenda,
            Long codSafra,
            String etapa,
            LocalDate dtaOperacao,
            String observacoes
    ) {}
}

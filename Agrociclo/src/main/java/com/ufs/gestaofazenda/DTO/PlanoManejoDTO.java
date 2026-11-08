package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class PlanoManejoDTO {
    public record Request(
            @NotNull Long codSafra,
            @NotBlank String operacoes,
            @NotNull LocalDate dtaInicio,
            @NotNull LocalDate dtaFim
    ) {}

    public record Response(
            Long planoManejoId,
            Long codFazenda,
            Long codSafra,
            String operacoes,
            LocalDate dtaInicio,
            LocalDate dtaFim,
            Integer versao
    ) {}
}

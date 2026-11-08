package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class ManejoDTO {
    public record Request(
            @NotNull Long codSafra,
            @NotBlank String operacao,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotNull Long codResponsavel
    ) {}

    public record Response(
            Long manejoId,
            Long codFazenda,
            Long codSafra,
            String operacao,
            LocalDate dtaOperacao,
            Long codResponsavel
    ) {}
}

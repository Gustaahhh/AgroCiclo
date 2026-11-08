package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class CargoDTO {
    public record Request(
            @NotBlank String nome,
            @NotBlank String atribuicoes,
            @NotNull @PositiveOrZero BigDecimal custoHoraReferencia
    ) {}

    public record Response(
            Long cargoId,
            Long codFazenda,
            String nome,
            String atribuicoes,
            BigDecimal custoHoraReferencia,
            boolean ativo
    ) {}
}

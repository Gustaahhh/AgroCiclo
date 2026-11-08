package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class MaquinaDTO {
    public record Request(
            @NotBlank String identificacao,
            @NotBlank String modelo,
            @NotNull @Min(1900) Integer ano,
            String chassi,
            boolean abastecivel,
            @Pattern(regexp = "HORAS|KM") String unidadeMedidor,
            @PositiveOrZero BigDecimal leitura,
            LocalDate dtaLeitura
    ) {}

    public record Response(
            Long maquinaId,
            Long codFazenda,
            String identificacao,
            String modelo,
            Integer ano,
            String chassi,
            boolean abastecivel,
            String unidadeMedidor,
            BigDecimal leitura,
            LocalDate dtaLeitura,
            boolean ativo
    ) {}
}

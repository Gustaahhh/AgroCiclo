package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class FuncionarioDTO {
    public record Request(
            @NotNull Long codCargo,
            @NotBlank String nome,
            String equipe,
            @NotBlank String horarioTrabalho,
            @PositiveOrZero BigDecimal custoHoraIndividual
    ) {}

    public record Response(
            Long funcionarioId,
            Long codFazenda,
            Long codCargo,
            String nome,
            String equipe,
            String horarioTrabalho,
            BigDecimal custoHoraIndividual,
            BigDecimal custoHoraEfetivo,
            boolean ativo
    ) {}
}

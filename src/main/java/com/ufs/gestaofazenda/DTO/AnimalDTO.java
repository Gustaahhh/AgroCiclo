package com.ufs.gestaofazenda.DTO;

import com.ufs.gestaofazenda.Entity.MotivoBaixaAnimal;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class AnimalDTO {
    public record Request(
            @NotNull Long codLoteAtual,
            @NotBlank String identificacao,
            @NotBlank String especie,
            @NotBlank String raca,
            @NotNull @Positive BigDecimal peso,
            @PositiveOrZero Integer idadeMeses,
            @PastOrPresent LocalDate dtaNascimento,
            @NotNull @PastOrPresent LocalDate dtaEntrada,
            String observacoes
    ) {}

    public record BaixaRequest(
            @NotNull(message = "Informe o motivo da baixa.") MotivoBaixaAnimal motivo
    ) {}

    public record Response(
            Long animalId,
            Long codFazenda,
            Long codLoteAtual,
            String identificacao,
            String especie,
            String raca,
            BigDecimal peso,
            Integer idadeMeses,
            LocalDate dtaNascimento,
            LocalDate dtaEntrada,
            String observacoes,
            LocalDate dtaBaixa,
            MotivoBaixaAnimal motivoBaixa,
            boolean ativo
    ) {}
}

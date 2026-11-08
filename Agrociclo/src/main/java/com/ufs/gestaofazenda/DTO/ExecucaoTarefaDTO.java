package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public class ExecucaoTarefaDTO {
    public record Request(
            @NotNull @PastOrPresent LocalDateTime dtaInicio,
            @NotNull @PastOrPresent LocalDateTime dtaFim,
            String observacoes
    ) {}
}

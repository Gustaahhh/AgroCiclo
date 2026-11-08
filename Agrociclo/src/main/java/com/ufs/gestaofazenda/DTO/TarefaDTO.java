package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class TarefaDTO {
    public record Request(
            @NotNull Long codExecutante,
            Long codSafra,
            Long codLote,
            @NotBlank String atividade,
            @NotBlank String local,
            @NotNull LocalDateTime dtaInicioPrevisto,
            @NotNull LocalDateTime dtaFimPrevisto,
            String observacoes
    ) {}

    public record Response(
            Long tarefaId,
            Long codFazenda,
            Long codExecutante,
            Long codSafra,
            Long codLote,
            String atividade,
            String local,
            LocalDateTime dtaInicioPrevisto,
            LocalDateTime dtaFimPrevisto,
            String status,
            LocalDateTime dtaInicioReal,
            LocalDateTime dtaFimReal,
            BigDecimal taxaPreservada,
            BigDecimal duracaoHoras,
            BigDecimal custoMaoObra,
            String observacoes
    ) {}
}

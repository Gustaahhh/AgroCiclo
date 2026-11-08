package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class AgendamentoSanitarioDTO {
    public record Request(
            @NotNull Long codCalendario,
            Long codAnimal,
            Long codLote,
            @NotNull Long codResponsavel,
            @NotNull @FutureOrPresent LocalDate dtaPrevista
    ) {}

    public record Response(
            Long agendamentoSanitarioId,
            Long codFazenda,
            Long codCalendario,
            Long codAnimal,
            Long codLote,
            Long codResponsavel,
            LocalDate dtaPrevista,
            boolean concluido
    ) {}
}

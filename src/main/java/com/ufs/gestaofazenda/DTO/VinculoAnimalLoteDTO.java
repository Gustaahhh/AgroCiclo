package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class VinculoAnimalLoteDTO {
    public record Request(
            @NotNull Long codAnimal,
            @NotNull Long codLote,
            @NotNull LocalDate dtaInicio,
            LocalDate dtaFim
    ) {}

    public record Response(
            Long vinculoAnimalLoteId,
            Long codFazenda,
            Long codAnimal,
            Long codLote,
            LocalDate dtaInicio,
            LocalDate dtaFim
    ) {}
}

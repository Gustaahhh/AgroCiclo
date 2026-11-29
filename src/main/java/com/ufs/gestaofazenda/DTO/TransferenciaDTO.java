package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class TransferenciaDTO {
    public record Request(
            @NotNull Long codLoteDestino,
            @NotNull @PastOrPresent LocalDate dtaOperacao
    ) {}
}

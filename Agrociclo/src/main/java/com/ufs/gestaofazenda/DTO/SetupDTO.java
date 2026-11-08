package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class SetupDTO {
    public record Request(
            @NotBlank String propriedadeNome,
            @NotNull @Positive BigDecimal areaHectares,
            @NotBlank String localizacao,
            @NotBlank String responsavel,
            @NotBlank String nomeProprietario,
            @NotBlank String login,
            @NotBlank @Size(min = 10, max = 72) String senha
    ) {}
}

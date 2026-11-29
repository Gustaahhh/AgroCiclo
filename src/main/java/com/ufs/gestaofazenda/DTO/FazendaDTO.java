package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class FazendaDTO {
    public record Request(
            @NotBlank String nome,
            @NotNull @Positive BigDecimal areaHectares,
            @NotBlank String localizacao,
            @NotBlank String responsavel
    ) {}

    public record Response(
            Long fazendaId,
            String nome,
            BigDecimal areaHectares,
            String localizacao,
            String responsavel,
            boolean ativa,
            Instant dtaCadastro
    ) {}
}

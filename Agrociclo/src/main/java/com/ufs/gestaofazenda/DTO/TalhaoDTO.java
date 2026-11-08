package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class TalhaoDTO {
    public record Request(
            @NotBlank String identificacao,
            @NotNull @Positive BigDecimal areaHectares,
            String localizacao,
            String descricaoLimites
    ) {}

    public record Response(
            Long talhaoId,
            Long codFazenda,
            String identificacao,
            BigDecimal areaHectares,
            String localizacao,
            String descricaoLimites,
            Instant dtaCadastro,
            boolean ativo
    ) {}
}

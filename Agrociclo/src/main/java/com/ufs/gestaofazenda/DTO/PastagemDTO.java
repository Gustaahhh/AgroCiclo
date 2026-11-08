package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class PastagemDTO {
    public record Request(
            @NotBlank String identificacao,
            @NotBlank String descricao
    ) {}

    public record Response(
            Long pastagemId,
            Long codFazenda,
            String identificacao,
            String descricao,
            boolean ativa
    ) {}
}

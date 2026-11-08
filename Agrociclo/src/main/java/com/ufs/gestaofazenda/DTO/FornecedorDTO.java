package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class FornecedorDTO {
    public record Request(
            @NotBlank String identificacao,
            @NotBlank String contato
    ) {}

    public record Response(
            Long fornecedorId,
            Long codFazenda,
            String identificacao,
            String contato,
            boolean ativo
    ) {}
}

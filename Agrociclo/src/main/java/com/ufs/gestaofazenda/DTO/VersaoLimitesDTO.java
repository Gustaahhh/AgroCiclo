package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class VersaoLimitesDTO {
    public record Request(
            @NotNull Long codTalhao,
            String descricaoLimites
    ) {}

    public record Response(
            Long versaoLimitesId,
            Long codFazenda,
            Long codTalhao,
            String descricaoLimites,
            Instant dtaRegistro
    ) {}
}

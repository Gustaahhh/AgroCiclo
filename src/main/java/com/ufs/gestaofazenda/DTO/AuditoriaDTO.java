package com.ufs.gestaofazenda.DTO;

import java.time.Instant;

public class AuditoriaDTO {
    public record Response(
            Long auditoriaId,
            Long codFazenda,
            String autor,
            String operacao,
            String entidade,
            Long codRegistro,
            Instant dtaOperacao,
            String solicitacao
    ) {}
}

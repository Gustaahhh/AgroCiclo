package com.ufs.gestaofazenda.DTO;

import lombok.Data;

import java.time.LocalDate;
import java.util.*;

public class AlertaDTO {
    public record Response(
            Long codRegistro,
            String categoria,
            String motivo,
            LocalDate dtaReferencia
    ) {}

    @Data
    public static class EnvioResponse {
        public String resultado;
        public String mensagem;
    }
}

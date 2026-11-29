package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import lombok.Data;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class MovimentacaoEstoqueDTO {
    public record Request(
            @NotNull Long codPartida,
            @NotBlank @Pattern(regexp = "ENTRADA|USO|DESCARTE") String tipo,
            @NotNull @Positive BigDecimal quantidade,
            @NotNull @PastOrPresent LocalDate dtaOperacao,
            @NotBlank String motivo,
            Long codSafra,
            Long codLote,
            Long codTarefa,
            String referenciaOrigem,
            Long codResponsavel,
            @NotBlank String unidade
    ) {}

    @Data
    public static class Response {
        public Long movimentacaoEstoqueId;
        public Long codFazenda;
        public Long codPartida;
        public String tipo;
        public BigDecimal quantidade;
        public String unidade;
        public LocalDate dtaOperacao;
        public String motivo;
        public BigDecimal valorTotalOrigem;
        public Long codSafra;
        public Long codLote;
        public Long codTarefa;
        public String referenciaOrigem;
        public Long codResponsavel;
    }
}

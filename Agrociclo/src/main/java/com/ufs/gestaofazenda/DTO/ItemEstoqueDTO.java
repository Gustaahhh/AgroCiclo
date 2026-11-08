package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.*;

import lombok.Data;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class ItemEstoqueDTO {
    public record Request(
            String codigo,
            @NotBlank String nome,
            @NotBlank @Pattern(regexp = "INSUMO|DEFENSIVO|RACAO|VACINA|MEDICAMENTO") String categoria,
            @NotBlank String unidadeMedida,
            @NotNull @PositiveOrZero BigDecimal estoqueMinimo
    ) {}

    @Data
    public static class Response {
        public Long itemEstoqueId;
        public Long codFazenda;
        public String codigo;
        public String nome;
        public String categoria;
        public String unidadeMedida;
        public BigDecimal estoqueMinimo;
        public boolean ativo;
        public BigDecimal saldo;
        public boolean abaixoMinimo;
    }
}

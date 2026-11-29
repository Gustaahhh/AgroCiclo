package com.ufs.gestaofazenda.DTO;

public class DashboardDTO {
    public record Response(
            RelatorioDTO.Response custos,
            RelatorioDTO.Response produtividade,
            FluxoCaixaDTO.Response fluxoCaixa
    ) {}
}

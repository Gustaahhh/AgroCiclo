package com.ufs.gestaofazenda.Service;

import com.ufs.gestaofazenda.DTO.DashboardDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROPRIETARIO')")
public class DashboardService {
    private final RelatorioService relatorioService;
    private final FluxoCaixaService fluxoCaixaService;

    @Transactional(readOnly = true)
    public DashboardDTO.Response consultar(LocalDate inicio, LocalDate fim) {
        return new DashboardDTO.Response(
                relatorioService.gerar("custos", inicio, fim, null, null, null),
                relatorioService.gerar("produtividade", inicio, fim, null, null, null),
                fluxoCaixaService.consultar(inicio, fim));
    }
}

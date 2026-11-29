package com.ufs.gestaofazenda.Service;

import com.ufs.gestaofazenda.Config.ContextoUsuario;
import com.ufs.gestaofazenda.DTO.*;
import com.ufs.gestaofazenda.Entity.*;
import com.ufs.gestaofazenda.Repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.*;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class VersaoPlanejamentoService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final PlanoManejoRepository planoManejoRepository;
    private final VersaoPlanejamentoRepository versaoPlanejamentoRepository;

    private VersaoPlanejamento buscarEntidade(Long id) {
        VersaoPlanejamento entidade =
                versaoPlanejamentoRepository
                        .findByVersaoPlanejamentoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "VersaoPlanejamento não encontrado nesta"
                                                    + " fazenda."));

        return entidade;
    }

    private VersaoPlanejamentoDTO.Response toResponse(
            VersaoPlanejamento entidade) {
        return new VersaoPlanejamentoDTO.Response(
                entidade.getVersaoPlanejamentoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getPlano() == null ? null : entidade.getPlano().getPlanoManejoId(),
                entidade.getOperacoes(),
                entidade.getDtaInicio(),
                entidade.getDtaFim(),
                entidade.getVersao());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<VersaoPlanejamentoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return versaoPlanejamentoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public VersaoPlanejamentoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

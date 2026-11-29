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
public class PlanoManutencaoService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final MaquinaRepository maquinaRepository;
    private final PlanoManutencaoRepository planoManutencaoRepository;

    private PlanoManutencao buscarEntidade(Long id) {
        PlanoManutencao entidade =
                planoManutencaoRepository
                        .findByPlanoManutencaoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "PlanoManutencao não encontrado nesta fazenda."));

        return entidade;
    }

    private PlanoManutencaoDTO.Response toResponse(
            PlanoManutencao entidade) {
        return new PlanoManutencaoDTO.Response(
                entidade.getPlanoManutencaoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getMaquina() == null ? null : entidade.getMaquina().getMaquinaId(),
                entidade.getServico(),
                entidade.getDtaPrevista(),
                entidade.getLimiteMedidor(),
                entidade.isConcluido(),
                entidade.getMaquina() == null ? null : entidade.getMaquina().getUnidadeMedidor());
    }

    private void aplicarRequest(
            PlanoManutencao entidade, PlanoManutencaoDTO.Request request) {
        entidade.setMaquina(
                request.codMaquina() == null
                        ? null
                        : maquinaRepository
                                .findById(request.codMaquina())
                                .filter(Maquina::isAtivo)
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Maquina inexistente ou de outra fazenda.")));
        entidade.setServico(request.servico().trim());
        entidade.setDtaPrevista(request.dtaPrevista());
        entidade.setLimiteMedidor(request.limiteMedidor());
        if (entidade.getDtaPrevista() == null && entidade.getLimiteMedidor() == null)
            throw erro("Informe data ou limite de uso.");
        if (entidade.getLimiteMedidor() != null
                && entidade.getMaquina().getUnidadeMedidor() == null)
            throw erro("Máquina sem medidor exige data.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public PlanoManutencaoDTO.Response cadastrar(
            PlanoManutencaoDTO.Request request) {
        contexto.bloquearFazenda();

        PlanoManutencao entidade = new PlanoManutencao();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = planoManutencaoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "PlanoManutencao", entidade.getPlanoManutencaoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<PlanoManutencaoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return planoManutencaoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public PlanoManutencaoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

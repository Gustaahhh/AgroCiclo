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
public class PlanoManejoService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final PlanoManejoRepository planoManejoRepository;
    private final SafraRepository safraRepository;
    private final VersaoPlanejamentoRepository versaoPlanejamentoRepository;

    private PlanoManejo buscarEntidade(Long id) {
        PlanoManejo entidade =
                planoManejoRepository
                        .findByPlanoManejoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "PlanoManejo não encontrado nesta fazenda."));

        return entidade;
    }

    private PlanoManejoDTO.Response toResponse(PlanoManejo entidade) {
        return new PlanoManejoDTO.Response(
                entidade.getPlanoManejoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getSafra() == null ? null : entidade.getSafra().getSafraId(),
                entidade.getOperacoes(),
                entidade.getDtaInicio(),
                entidade.getDtaFim(),
                entidade.getVersao());
    }

    private void aplicarRequest(
            PlanoManejo entidade, PlanoManejoDTO.Request request) {
        entidade.setSafra(
                request.codSafra() == null
                        ? null
                        : safraRepository
                                .findById(request.codSafra())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(() -> erro("Safra inexistente ou de outra fazenda.")));
        entidade.setOperacoes(request.operacoes().trim());
        entidade.setDtaInicio(request.dtaInicio());
        entidade.setDtaFim(request.dtaFim());
        if (entidade.getDtaFim().isBefore(entidade.getDtaInicio())) throw erro("Período inválido.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public PlanoManejoDTO.Response cadastrar(PlanoManejoDTO.Request request) {
        contexto.bloquearFazenda();

        PlanoManejo entidade = new PlanoManejo();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = planoManejoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "PlanoManejo", entidade.getPlanoManejoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<PlanoManejoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return planoManejoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public PlanoManejoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public PlanoManejoDTO.Response atualizar(
            Long id, PlanoManejoDTO.Request request) {
        contexto.bloquearFazenda();
        PlanoManejo plano = buscarEntidade(id);
        if (!plano.getSafra().getSafraId().equals(request.codSafra()))
            throw erro("A revisão não pode trocar a safra de origem.");
        VersaoPlanejamento versao = new VersaoPlanejamento();
        versao.setFazenda(plano.getFazenda());
        versao.setPlano(plano);
        versao.setOperacoes(plano.getOperacoes());
        versao.setDtaInicio(plano.getDtaInicio());
        versao.setDtaFim(plano.getDtaFim());
        versao.setVersao(plano.getVersao());
        versaoPlanejamentoRepository.save(versao);
        aplicarRequest(plano, request);
        plano.setVersao(plano.getVersao() + 1);
        auditoriaService.registrar("ALTERACAO", "PlanoManejo", id);
        return toResponse(plano);
    }
}

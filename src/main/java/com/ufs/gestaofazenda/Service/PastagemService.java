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
public class PastagemService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final LoteRepository loteRepository;
    private final PastagemRepository pastagemRepository;

    private Pastagem buscarEntidade(Long id) {
        Pastagem entidade =
                pastagemRepository
                        .findByPastagemIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Pastagem não encontrado nesta fazenda."));

        return entidade;
    }

    private PastagemDTO.Response toResponse(Pastagem entidade) {
        return new PastagemDTO.Response(
                entidade.getPastagemId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getIdentificacao(),
                entidade.getDescricao(),
                entidade.isAtiva());
    }

    private void aplicarRequest(Pastagem entidade, PastagemDTO.Request request) {
        entidade.setIdentificacao(request.identificacao().trim());
        entidade.setDescricao(request.descricao().trim());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public PastagemDTO.Response cadastrar(PastagemDTO.Request request) {
        contexto.bloquearFazenda();
        if (pastagemRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        e ->
                                e.getIdentificacao()
                                        .equalsIgnoreCase(request.identificacao().trim())))
            throw erro("Pastagem já cadastrado.");
        Pastagem entidade = new Pastagem();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = pastagemRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Pastagem", entidade.getPastagemId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<PastagemDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return pastagemRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public PastagemDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public PastagemDTO.Response atualizar(Long id, PastagemDTO.Request request) {
        contexto.bloquearFazenda();
        Pastagem entidade = buscarEntidade(id);
        aplicarRequest(entidade, request);
        entidade = pastagemRepository.saveAndFlush(entidade);
        auditoriaService.registrar("ALTERACAO", "Pastagem", id);
        return toResponse(entidade);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void alterarSituacao(Long id, boolean ativo) {
        contexto.bloquearFazenda();
        Pastagem entidade = buscarEntidade(id);
        if (entidade.isAtiva() == ativo) return;
        if (!ativo && loteRepository.existsByPastagemAtual_PastagemIdAndAtivoTrue(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Encerre ou transfira os lotes ativos antes de desativar a pastagem.");
        }
        entidade.setAtiva(ativo);
        auditoriaService.registrar(ativo ? "REATIVACAO" : "DESATIVACAO", "Pastagem", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void excluir(Long id) {
        contexto.bloquearFazenda();
        Pastagem entidade = buscarEntidade(id);
        pastagemRepository.delete(entidade);
        pastagemRepository.flush();
        auditoriaService.registrar("EXCLUSAO", "Pastagem", id);
    }
}

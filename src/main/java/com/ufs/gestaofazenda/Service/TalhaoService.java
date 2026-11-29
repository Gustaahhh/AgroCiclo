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
public class TalhaoService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final TalhaoRepository talhaoRepository;
    private final VersaoLimitesRepository versaoLimitesRepository;

    private Talhao buscarEntidade(Long id) {
        Talhao entidade =
                talhaoRepository
                        .findByTalhaoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Talhao não encontrado nesta fazenda."));

        return entidade;
    }

    private TalhaoDTO.Response toResponse(Talhao entidade) {
        return new TalhaoDTO.Response(
                entidade.getTalhaoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getIdentificacao(),
                entidade.getAreaHectares(),
                entidade.getLocalizacao(),
                entidade.getDescricaoLimites(),
                entidade.getDtaCadastro(),
                entidade.isAtivo());
    }

    private void aplicarRequest(Talhao entidade, TalhaoDTO.Request request) {
        String anteriorLimites = entidade.getDescricaoLimites();
        entidade.setIdentificacao(request.identificacao().trim());
        entidade.setAreaHectares(request.areaHectares());
        entidade.setLocalizacao(request.localizacao());
        entidade.setDescricaoLimites(request.descricaoLimites());
        if (entidade.getAreaHectares().compareTo(contexto.fazenda().getAreaHectares()) > 0)
            throw erro("Área do talhão não pode exceder a área da fazenda.");
        if (entidade.getTalhaoId() != null) {
            VersaoLimites versao = new VersaoLimites();
            versao.setFazenda(entidade.getFazenda());
            versao.setTalhao(entidade);
            versao.setDescricaoLimites(anteriorLimites);
            versaoLimitesRepository.save(versao);
        }
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public TalhaoDTO.Response cadastrar(TalhaoDTO.Request request) {
        contexto.bloquearFazenda();
        if (talhaoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        e ->
                                e.getIdentificacao()
                                        .equalsIgnoreCase(request.identificacao().trim())))
            throw erro("Talhao já cadastrado.");
        Talhao entidade = new Talhao();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = talhaoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Talhao", entidade.getTalhaoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<TalhaoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return talhaoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public TalhaoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public TalhaoDTO.Response atualizar(Long id, TalhaoDTO.Request request) {
        contexto.bloquearFazenda();
        Talhao entidade = buscarEntidade(id);
        aplicarRequest(entidade, request);
        entidade = talhaoRepository.saveAndFlush(entidade);
        auditoriaService.registrar("ALTERACAO", "Talhao", id);
        return toResponse(entidade);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void alterarSituacao(Long id, boolean ativo) {
        contexto.bloquearFazenda();
        Talhao entidade = buscarEntidade(id);
        if (entidade.isAtivo() == ativo) return;
        entidade.setAtivo(ativo);
        auditoriaService.registrar(ativo ? "REATIVACAO" : "DESATIVACAO", "Talhao", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void excluir(Long id) {
        contexto.bloquearFazenda();
        Talhao entidade = buscarEntidade(id);
        talhaoRepository.delete(entidade);
        talhaoRepository.flush();
        auditoriaService.registrar("EXCLUSAO", "Talhao", id);
    }
}

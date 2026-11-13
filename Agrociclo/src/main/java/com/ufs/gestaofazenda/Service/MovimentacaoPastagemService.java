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
public class MovimentacaoPastagemService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final LoteRepository loteRepository;
    private final MovimentacaoPastagemRepository movimentacaoPastagemRepository;
    private final PastagemRepository pastagemRepository;

    private MovimentacaoPastagem buscarEntidade(Long id) {
        MovimentacaoPastagem entidade =
                movimentacaoPastagemRepository
                        .findByMovimentacaoPastagemIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "MovimentacaoPastagem não encontrado nesta"
                                                    + " fazenda."));

        return entidade;
    }

    private MovimentacaoPastagemDTO.Response toResponse(
            MovimentacaoPastagem entidade) {
        return new MovimentacaoPastagemDTO.Response(
                entidade.getMovimentacaoPastagemId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getOrigem() == null ? null : entidade.getOrigem().getPastagemId(),
                entidade.getDestino() == null ? null : entidade.getDestino().getPastagemId(),
                entidade.getDtaOperacao());
    }

    private void aplicarRequest(
            MovimentacaoPastagem entidade,
            MovimentacaoPastagemDTO.Request request) {
        entidade.setLote(
                request.codLote() == null
                        ? null
                        : loteRepository
                                .findById(request.codLote())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(() -> erro("Lote inexistente ou de outra fazenda.")));
        entidade.setOrigem(
                request.codOrigem() == null
                        ? null
                        : pastagemRepository
                                .findById(request.codOrigem())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Pastagem inexistente ou de outra fazenda.")));
        entidade.setDestino(
                request.codDestino() == null
                        ? null
                        : pastagemRepository
                                .findById(request.codDestino())
                                .filter(Pastagem::isAtiva)
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Pastagem inexistente ou de outra fazenda.")));
        entidade.setDtaOperacao(request.dtaOperacao());
        Lote lote = loteRepository.bloquear(entidade.getLote().getLoteId()).orElseThrow();
        RebanhoService.exigirLoteAtivo(lote);
        if (entidade.getOrigem() != null) throw erro("Origem é determinada pelo sistema.");
        var ultima =
                movimentacaoPastagemRepository
                        .findByFazenda_FazendaId(contexto.codFazenda())
                        .stream()
                        .filter(m -> m.getLote().getLoteId().equals(lote.getLoteId()))
                        .map(MovimentacaoPastagem::getDtaOperacao)
                        .max(LocalDate::compareTo)
                        .orElse(lote.getDtaFormacao());
        if (entidade.getDtaOperacao().isBefore(ultima)
                || entidade.getDestino()
                        .getPastagemId()
                        .equals(lote.getPastagemAtual().getPastagemId()))
            throw erro("Data inválida ou destino igual à origem.");
        entidade.setOrigem(lote.getPastagemAtual());
        lote.setPastagemAtual(entidade.getDestino());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public MovimentacaoPastagemDTO.Response cadastrar(
            MovimentacaoPastagemDTO.Request request) {
        contexto.bloquearFazenda();

        MovimentacaoPastagem entidade = new MovimentacaoPastagem();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = movimentacaoPastagemRepository.saveAndFlush(entidade);

        auditoriaService.registrar(
                "INCLUSAO", "MovimentacaoPastagem", entidade.getMovimentacaoPastagemId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<MovimentacaoPastagemDTO.Response> listar(
            int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return movimentacaoPastagemRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public MovimentacaoPastagemDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

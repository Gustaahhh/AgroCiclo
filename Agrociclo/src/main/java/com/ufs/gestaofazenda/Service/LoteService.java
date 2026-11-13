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
public class LoteService {
    private final AnimalRepository animalRepository;
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final LoteRepository loteRepository;
    private final MovimentacaoPastagemRepository movimentacaoPastagemRepository;
    private final PastagemRepository pastagemRepository;
    private final VinculoAnimalLoteRepository vinculoAnimalLoteRepository;

    private Lote buscarEntidade(Long id) {
        Lote entidade =
                loteRepository
                        .findByLoteIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Lote não encontrado nesta fazenda."));

        return entidade;
    }

    private LoteDTO.Response toResponse(Lote entidade) {
        return new LoteDTO.Response(
                entidade.getLoteId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getPastagemAtual() == null ? null : entidade.getPastagemAtual().getPastagemId(),
                entidade.getIdentificacao(),
                entidade.getDtaFormacao(),
                entidade.getDtaEncerramento(),
                entidade.isAtivo());
    }

    private void aplicarRequest(Lote entidade, LoteDTO.Request request) {
        entidade.setPastagemAtual(
                request.codPastagemAtual() == null
                        ? null
                        : pastagemRepository
                                .findById(request.codPastagemAtual())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Pastagem inexistente ou de outra fazenda.")));
        entidade.setIdentificacao(request.identificacao().trim());
        entidade.setDtaFormacao(request.dtaFormacao());
        if (!entidade.getPastagemAtual().isAtiva()) throw erro("Pastagem inativa.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public LoteDTO.Response cadastrar(LoteDTO.Request request) {
        contexto.bloquearFazenda();
        if (loteRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        e ->
                                e.getIdentificacao()
                                        .equalsIgnoreCase(request.identificacao().trim())))
            throw erro("Lote já cadastrado.");
        Lote entidade = new Lote();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = loteRepository.saveAndFlush(entidade);
        MovimentacaoPastagem movimento = new MovimentacaoPastagem();
        movimento.setFazenda(entidade.getFazenda());
        movimento.setLote(entidade);
        movimento.setDestino(entidade.getPastagemAtual());
        movimento.setDtaOperacao(entidade.getDtaFormacao());
        movimentacaoPastagemRepository.save(movimento);
        auditoriaService.registrar("INCLUSAO", "Lote", entidade.getLoteId());
        return toResponse(entidade);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void encerrar(Long id) {
        contexto.bloquearFazenda();
        Lote lote = buscarEntidade(id);
        if (!lote.isAtivo()) return;
        if (animalRepository.existsByLoteAtual_LoteIdAndAtivoTrue(id)
                || vinculoAnimalLoteRepository.existsByLote_LoteIdAndDtaFimIsNull(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O lote possui animais ativos ou vínculos abertos. Transfira ou dê baixa nos animais antes de encerrar.");
        }
        LocalDate hoje = LocalDate.now();
        if (hoje.isBefore(lote.getDtaFormacao())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A data de encerramento é anterior à formação do lote.");
        }
        lote.setAtivo(false);
        lote.setDtaEncerramento(hoje);
        auditoriaService.registrar("ENCERRAMENTO", "Lote", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void reativar(Long id) {
        contexto.bloquearFazenda();
        Lote lote = buscarEntidade(id);
        if (lote.isAtivo()) return;
        if (!lote.getPastagemAtual().isAtiva()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O lote não pode ser reativado enquanto a pastagem estiver inativa.");
        }
        lote.setAtivo(true);
        lote.setDtaEncerramento(null);
        auditoriaService.registrar("REATIVACAO", "Lote", id);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<LoteDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return loteRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public LoteDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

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
public class LiquidacaoService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final LancamentoRepository lancamentoRepository;
    private final LiquidacaoRepository liquidacaoRepository;

    private Liquidacao buscarEntidade(Long id) {
        Liquidacao entidade =
                liquidacaoRepository
                        .findByLiquidacaoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Liquidacao não encontrado nesta fazenda."));

        return entidade;
    }

    private LiquidacaoDTO.Response toResponse(Liquidacao entidade) {
        return new LiquidacaoDTO.Response(
                entidade.getLiquidacaoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getLancamento() == null ? null : entidade.getLancamento().getLancamentoId(),
                entidade.getDtaOperacao(),
                entidade.getValor(),
                entidade.getComprovante());
    }

    private void aplicarRequest(
            Liquidacao entidade, LiquidacaoDTO.Request request) {
        entidade.setLancamento(
                request.codLancamento() == null
                        ? null
                        : lancamentoRepository
                                .findById(request.codLancamento())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Lancamento inexistente ou de outra fazenda.")));
        entidade.setDtaOperacao(request.dtaOperacao());
        entidade.setValor(request.valor());
        entidade.setComprovante(request.comprovante().trim());
        Lancamento lancamento =
                lancamentoRepository
                        .bloquear(entidade.getLancamento().getLancamentoId())
                        .orElseThrow();
        if (entidade.getDtaOperacao().isBefore(lancamento.getDtaOperacao()))
            throw erro("Liquidação anterior à origem.");
        if (entidade.getValor()
                        .compareTo(lancamento.getValor().subtract(lancamento.getValorLiquidado()))
                > 0) throw erro("Valor superior ao saldo pendente.");
        if (liquidacaoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(l -> l.getComprovante().equals(entidade.getComprovante())))
            throw erro("Comprovante já utilizado.");
        lancamento.setValorLiquidado(lancamento.getValorLiquidado().add(entidade.getValor()));
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public LiquidacaoDTO.Response cadastrar(LiquidacaoDTO.Request request) {
        contexto.bloquearFazenda();

        Liquidacao entidade = new Liquidacao();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = liquidacaoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Liquidacao", entidade.getLiquidacaoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public List<LiquidacaoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return liquidacaoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public LiquidacaoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

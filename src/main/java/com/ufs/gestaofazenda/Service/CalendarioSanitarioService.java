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
public class CalendarioSanitarioService {
    private final AuditoriaService auditoriaService;
    private final CalendarioSanitarioRepository calendarioSanitarioRepository;
    private final ContextoUsuario contexto;
    private final ItemEstoqueRepository itemEstoqueRepository;
    private final LoteRepository loteRepository;

    private CalendarioSanitario buscarEntidade(Long id) {
        CalendarioSanitario entidade =
                calendarioSanitarioRepository
                        .findByCalendarioSanitarioIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "CalendarioSanitario não encontrado nesta"
                                                    + " fazenda."));

        return entidade;
    }

    private CalendarioSanitarioDTO.Response toResponse(
            CalendarioSanitario entidade) {
        return new CalendarioSanitarioDTO.Response(
                entidade.getCalendarioSanitarioId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getEspecie(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getProduto() == null ? null : entidade.getProduto().getItemEstoqueId(),
                entidade.getAcao(),
                entidade.getOrientacaoTecnica(),
                entidade.getDtaPrevista(),
                entidade.getIntervaloDias());
    }

    private void aplicarRequest(
            CalendarioSanitario entidade,
            CalendarioSanitarioDTO.Request request) {
        entidade.setEspecie(request.especie());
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
        entidade.setProduto(
                request.codProduto() == null
                        ? null
                        : itemEstoqueRepository
                                .findById(request.codProduto())
                                .filter(ItemEstoque::isAtivo)
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () ->
                                                erro(
                                                        "ItemEstoque inexistente ou de outra"
                                                            + " fazenda.")));
        entidade.setAcao(request.acao().trim());
        entidade.setOrientacaoTecnica(request.orientacaoTecnica().trim());
        RebanhoService.exigirLoteAtivo(entidade.getLote());
        entidade.setDtaPrevista(request.dtaPrevista());
        entidade.setIntervaloDias(request.intervaloDias());
        if ((entidade.getEspecie() == null || entidade.getEspecie().isBlank())
                && entidade.getLote() == null) throw erro("Informe espécie ou lote.");
        if (entidade.getDtaPrevista() == null && entidade.getIntervaloDias() == null)
            throw erro("Informe data ou intervalo técnico.");
        if (!Set.of("VACINA", "MEDICAMENTO").contains(entidade.getProduto().getCategoria()))
            throw erro("Produto não sanitário.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public CalendarioSanitarioDTO.Response cadastrar(
            CalendarioSanitarioDTO.Request request) {
        contexto.bloquearFazenda();

        CalendarioSanitario entidade = new CalendarioSanitario();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = calendarioSanitarioRepository.saveAndFlush(entidade);

        auditoriaService.registrar(
                "INCLUSAO", "CalendarioSanitario", entidade.getCalendarioSanitarioId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<CalendarioSanitarioDTO.Response> listar(
            int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return calendarioSanitarioRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public CalendarioSanitarioDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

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
public class PartidaEstoqueService {
    private final AuditoriaService auditoriaService;
    private final CompraRepository compraRepository;
    private final ContextoUsuario contexto;
    private final ItemEstoqueRepository itemEstoqueRepository;
    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    private final PartidaEstoqueRepository partidaEstoqueRepository;

    private PartidaEstoque buscarEntidade(Long id) {
        PartidaEstoque entidade =
                partidaEstoqueRepository
                        .findByPartidaEstoqueIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "PartidaEstoque não encontrado nesta fazenda."));

        return entidade;
    }

    private PartidaEstoqueDTO.Response toResponse(
            PartidaEstoque entidade) {
        return new PartidaEstoqueDTO.Response(
                entidade.getPartidaEstoqueId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getItem() == null ? null : entidade.getItem().getItemEstoqueId(),
                entidade.getCompra() == null ? null : entidade.getCompra().getCompraId(),
                entidade.getCodigoLote(),
                entidade.getDtaEntrada(),
                entidade.getDtaValidade(),
                entidade.getQuantidadeInicial(),
                entidade.getQuantidadeAtual(),
                contexto.proprietario() ? entidade.getValorUnitarioOrigem() : null,
                entidade.getReferenciaOrigem(),
                entidade.getItem() == null ? null : entidade.getItem().getUnidadeMedida(),
                entidade.getItem() != null && entidade.getItem().isAtivo());
    }

    private void aplicarRequest(
            PartidaEstoque entidade, PartidaEstoqueDTO.Request request) {
        entidade.setItem(
                request.codItem() == null
                        ? null
                        : itemEstoqueRepository
                                .findById(request.codItem())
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
        entidade.setCompra(
                request.codCompra() == null
                        ? null
                        : compraRepository
                                .findById(request.codCompra())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Compra inexistente ou de outra fazenda.")));
        entidade.setCodigoLote(request.codigoLote());
        entidade.setDtaEntrada(request.dtaEntrada());
        entidade.setDtaValidade(request.dtaValidade());
        entidade.setQuantidadeInicial(request.quantidadeInicial());
        entidade.setValorUnitarioOrigem(request.valorUnitarioOrigem());
        entidade.setReferenciaOrigem(request.referenciaOrigem());
        if (!entidade.getItem().isAtivo()) throw erro("Item inativo.");
        if (!request.unidade().equals(entidade.getItem().getUnidadeMedida()))
            throw erro("Unidade incompatível.");
        if (entidade.getCompra() != null)
            throw erro("Entradas de compra devem ser registradas em compras.");
        if (entidade.getReferenciaOrigem() == null || entidade.getReferenciaOrigem().isBlank())
            throw erro("Informe a origem documentada da entrada.");
        if (partidaEstoqueRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(p -> entidade.getReferenciaOrigem().equals(p.getReferenciaOrigem())))
            throw erro("Origem de entrada já registrada.");
        if (entidade.getDtaValidade() != null
                && entidade.getDtaValidade().isBefore(entidade.getDtaEntrada()))
            throw erro("Validade anterior à entrada.");
        entidade.setQuantidadeAtual(entidade.getQuantidadeInicial());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    private void registrarEntrada(PartidaEstoque partida) {
        MovimentacaoEstoque movimento = new MovimentacaoEstoque();
        movimento.setFazenda(partida.getFazenda());
        movimento.setPartida(partida);
        movimento.setTipo("ENTRADA");
        movimento.setQuantidade(partida.getQuantidadeInicial());
        movimento.setDtaOperacao(partida.getDtaEntrada());
        movimento.setMotivo("Recebimento documentado");
        movimento.setValorTotalOrigem(
                partida.getQuantidadeInicial().multiply(partida.getValorUnitarioOrigem()));
        movimento.setReferenciaOrigem(partida.getReferenciaOrigem());
        movimentacaoEstoqueRepository.save(movimento);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public PartidaEstoqueDTO.Response cadastrar(
            PartidaEstoqueDTO.Request request) {
        contexto.bloquearFazenda();

        PartidaEstoque entidade = new PartidaEstoque();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = partidaEstoqueRepository.saveAndFlush(entidade);
        registrarEntrada(entidade);
        auditoriaService.registrar("INCLUSAO", "PartidaEstoque", entidade.getPartidaEstoqueId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<PartidaEstoqueDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return partidaEstoqueRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public PartidaEstoqueDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    public void receberCompra(Compra compra, ItemCompra item, int indice) {
        if (item.getDtaValidade() != null
                && item.getDtaValidade().isBefore(compra.getDtaOperacao()))
            throw erro("Validade anterior ao recebimento.");
        PartidaEstoque partida = new PartidaEstoque();
        partida.setFazenda(compra.getFazenda());
        partida.setCompra(compra);
        partida.setItem(item.getItem());
        partida.setCodigoLote(item.getCodigoLote());
        partida.setDtaEntrada(compra.getDtaOperacao());
        partida.setDtaValidade(item.getDtaValidade());
        partida.setQuantidadeInicial(item.getQuantidade());
        partida.setQuantidadeAtual(item.getQuantidade());
        partida.setValorUnitarioOrigem(item.getValorUnitario());
        partida.setReferenciaOrigem("COMPRA:" + compra.getCompraId() + ":" + indice);
        partida = partidaEstoqueRepository.save(partida);
        registrarEntrada(partida);
        auditoriaService.registrar("ENTRADA", "PartidaEstoque", partida.getPartidaEstoqueId());
    }
}

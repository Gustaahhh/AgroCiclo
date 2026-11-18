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
public class CompraService {
    private final AuditoriaService auditoriaService;
    private final CompraRepository compraRepository;
    private final ContextoUsuario contexto;
    private final FornecedorRepository fornecedorRepository;
    private final ItemCompraRepository itemCompraRepository;
    private final ItemEstoqueRepository itemEstoqueRepository;
    private final LancamentoService lancamentoService;
    private final PartidaEstoqueService partidaEstoqueService;

    private Compra buscarEntidade(Long id) {
        Compra entidade =
                compraRepository
                        .findByCompraIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Compra não encontrado nesta fazenda."));

        return entidade;
    }

    private CompraDTO.Response toResponse(Compra entidade) {
        return new CompraDTO.Response(
                entidade.getCompraId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getFornecedor() == null ? null : entidade.getFornecedor().getFornecedorId(),
                entidade.getReferencia(),
                entidade.getDtaOperacao(),
                entidade.getTotal());
    }

    private void aplicarRequest(Compra entidade, CompraDTO.Request request) {
        entidade.setFornecedor(
                request.codFornecedor() == null
                        ? null
                        : fornecedorRepository
                                .findById(request.codFornecedor())
                                .filter(Fornecedor::isAtivo)
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Fornecedor inexistente ou de outra fazenda.")));
        entidade.setReferencia(request.referencia().trim());
        entidade.setDtaOperacao(request.dtaOperacao());
        entidade.setTotal(request.total());
        if (compraRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        c ->
                                c.getFornecedor()
                                                .getFornecedorId()
                                                .equals(entidade.getFornecedor().getFornecedorId())
                                        && c.getReferencia().equals(entidade.getReferencia())))
            throw erro("Compra já registrada para o fornecedor.");
        BigDecimal calculado =
                request.itens().stream()
                        .map(i -> i.quantidade().multiply(i.valorUnitario()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (calculado.compareTo(entidade.getTotal()) != 0)
            throw erro("Total divergente da soma dos itens.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public CompraDTO.Response cadastrar(CompraDTO.Request request) {
        contexto.bloquearFazenda();

        Compra entidade = new Compra();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = compraRepository.saveAndFlush(entidade);
        int indice = 0;
        for (var itemRequest : request.itens()) {
            ItemEstoque item =
                    itemEstoqueRepository
                            .findByItemEstoqueIdAndFazenda_FazendaId(
                                    itemRequest.codItem(), contexto.codFazenda())
                            .orElseThrow(() -> erro("Item de outra fazenda ou inexistente."));
            if (!itemRequest.unidade().equals(item.getUnidadeMedida()) || !item.isAtivo())
                throw erro("Unidade incompatível ou item inativo.");
            ItemCompra detalhe = new ItemCompra();
            detalhe.setFazenda(entidade.getFazenda());
            detalhe.setCompra(entidade);
            detalhe.setItem(item);
            detalhe.setQuantidade(itemRequest.quantidade());
            detalhe.setUnidade(itemRequest.unidade());
            detalhe.setValorUnitario(itemRequest.valorUnitario());
            detalhe.setCodigoLote(itemRequest.codigoLote());
            detalhe.setDtaValidade(itemRequest.dtaValidade());
            itemCompraRepository.save(detalhe);
            partidaEstoqueService.receberCompra(entidade, detalhe, ++indice);
        }
        lancamentoService.obrigacaoCompra(entidade);
        auditoriaService.registrar("INCLUSAO", "Compra", entidade.getCompraId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<CompraDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return compraRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public CompraDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

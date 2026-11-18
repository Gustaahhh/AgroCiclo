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
public class ItemCompraService {
    private final AuditoriaService auditoriaService;
    private final CompraRepository compraRepository;
    private final ContextoUsuario contexto;
    private final ItemCompraRepository itemCompraRepository;
    private final ItemEstoqueRepository itemEstoqueRepository;

    private ItemCompra buscarEntidade(Long id) {
        ItemCompra entidade =
                itemCompraRepository
                        .findByItemCompraIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "ItemCompra não encontrado nesta fazenda."));

        return entidade;
    }

    private ItemCompraDTO.Response toResponse(ItemCompra entidade) {
        return new ItemCompraDTO.Response(
                entidade.getItemCompraId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getCompra() == null ? null : entidade.getCompra().getCompraId(),
                entidade.getItem() == null ? null : entidade.getItem().getItemEstoqueId(),
                entidade.getQuantidade(),
                entidade.getUnidade(),
                entidade.getValorUnitario(),
                entidade.getCodigoLote(),
                entidade.getDtaValidade());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<ItemCompraDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return itemCompraRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ItemCompraDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

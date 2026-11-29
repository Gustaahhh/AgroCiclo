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
public class ItemEstoqueService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final ItemEstoqueRepository itemEstoqueRepository;
    private final PartidaEstoqueRepository partidaEstoqueRepository;

    private ItemEstoque buscarEntidade(Long id) {
        ItemEstoque entidade =
                itemEstoqueRepository
                        .findByItemEstoqueIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "ItemEstoque não encontrado nesta fazenda."));

        return entidade;
    }

    private ItemEstoqueDTO.Response toResponse(ItemEstoque entidade) {
        ItemEstoqueDTO.Response response = new ItemEstoqueDTO.Response();
        response.setItemEstoqueId(entidade.getItemEstoqueId());
        response.setCodFazenda(entidade.getFazenda().getFazendaId());
        response.setCodigo(entidade.getCodigo());
        response.setNome(entidade.getNome());
        response.setCategoria(entidade.getCategoria());
        response.setUnidadeMedida(entidade.getUnidadeMedida());
        response.setEstoqueMinimo(entidade.getEstoqueMinimo());
        response.setAtivo(entidade.isAtivo());
        BigDecimal saldo =
                partidaEstoqueRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                        .filter(
                                p ->
                                        p.getItem()
                                                .getItemEstoqueId()
                                                .equals(entidade.getItemEstoqueId()))
                        .map(PartidaEstoque::getQuantidadeAtual)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        response.setSaldo(saldo);
        response.setAbaixoMinimo(saldo.compareTo(entidade.getEstoqueMinimo()) < 0);
        return response;
    }

    private void aplicarRequest(
            ItemEstoque entidade, ItemEstoqueDTO.Request request) {
        entidade.setCodigo(request.codigo());
        entidade.setNome(request.nome().trim());
        entidade.setCategoria(request.categoria().trim());
        entidade.setUnidadeMedida(request.unidadeMedida().trim());
        entidade.setEstoqueMinimo(request.estoqueMinimo());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ItemEstoqueDTO.Response cadastrar(ItemEstoqueDTO.Request request) {
        contexto.bloquearFazenda();
        if (itemEstoqueRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(e -> e.getNome().equalsIgnoreCase(request.nome().trim())))
            throw erro("ItemEstoque já cadastrado.");
        ItemEstoque entidade = new ItemEstoque();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = itemEstoqueRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "ItemEstoque", entidade.getItemEstoqueId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<ItemEstoqueDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return itemEstoqueRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public ItemEstoqueDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ItemEstoqueDTO.Response atualizar(
            Long id, ItemEstoqueDTO.Request request) {
        contexto.bloquearFazenda();
        ItemEstoque entidade = buscarEntidade(id);
        if (!entidade.getUnidadeMedida().equalsIgnoreCase(request.unidadeMedida().trim())
                && partidaEstoqueRepository.existsByItem_ItemEstoqueId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A unidade não pode ser alterada depois que o item possui partidas registradas.");
        }
        aplicarRequest(entidade, request);
        entidade = itemEstoqueRepository.saveAndFlush(entidade);
        auditoriaService.registrar("ALTERACAO", "ItemEstoque", id);
        return toResponse(entidade);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void alterarSituacao(Long id, boolean ativo) {
        contexto.bloquearFazenda();
        ItemEstoque entidade = buscarEntidade(id);
        if (entidade.isAtivo() == ativo) return;
        entidade.setAtivo(ativo);
        auditoriaService.registrar(ativo ? "REATIVACAO" : "DESATIVACAO", "ItemEstoque", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void excluir(Long id) {
        contexto.bloquearFazenda();
        ItemEstoque entidade = buscarEntidade(id);
        itemEstoqueRepository.delete(entidade);
        itemEstoqueRepository.flush();
        auditoriaService.registrar("EXCLUSAO", "ItemEstoque", id);
    }
}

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
public class FornecedorService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final FornecedorRepository fornecedorRepository;

    private Fornecedor buscarEntidade(Long id) {
        Fornecedor entidade =
                fornecedorRepository
                        .findByFornecedorIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Fornecedor não encontrado nesta fazenda."));

        return entidade;
    }

    private FornecedorDTO.Response toResponse(Fornecedor entidade) {
        return new FornecedorDTO.Response(
                entidade.getFornecedorId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getIdentificacao(),
                entidade.getContato(),
                entidade.isAtivo());
    }

    private void aplicarRequest(
            Fornecedor entidade, FornecedorDTO.Request request) {
        entidade.setIdentificacao(request.identificacao().trim());
        entidade.setContato(request.contato().trim());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public FornecedorDTO.Response cadastrar(FornecedorDTO.Request request) {
        contexto.bloquearFazenda();
        if (fornecedorRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        e ->
                                e.getIdentificacao()
                                        .equalsIgnoreCase(request.identificacao().trim())))
            throw erro("Fornecedor já cadastrado.");
        Fornecedor entidade = new Fornecedor();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = fornecedorRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Fornecedor", entidade.getFornecedorId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<FornecedorDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return fornecedorRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public FornecedorDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public FornecedorDTO.Response atualizar(
            Long id, FornecedorDTO.Request request) {
        contexto.bloquearFazenda();
        Fornecedor entidade = buscarEntidade(id);
        aplicarRequest(entidade, request);
        entidade = fornecedorRepository.saveAndFlush(entidade);
        auditoriaService.registrar("ALTERACAO", "Fornecedor", id);
        return toResponse(entidade);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void alterarSituacao(Long id, boolean ativo) {
        contexto.bloquearFazenda();
        Fornecedor entidade = buscarEntidade(id);
        if (entidade.isAtivo() == ativo) return;
        entidade.setAtivo(ativo);
        auditoriaService.registrar(ativo ? "REATIVACAO" : "DESATIVACAO", "Fornecedor", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void excluir(Long id) {
        contexto.bloquearFazenda();
        Fornecedor entidade = buscarEntidade(id);
        fornecedorRepository.delete(entidade);
        fornecedorRepository.flush();
        auditoriaService.registrar("EXCLUSAO", "Fornecedor", id);
    }
}

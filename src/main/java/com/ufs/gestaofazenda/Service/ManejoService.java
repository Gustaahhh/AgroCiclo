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
public class ManejoService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final FuncionarioRepository funcionarioRepository;
    private final ManejoRepository manejoRepository;
    private final SafraRepository safraRepository;

    private Manejo buscarEntidade(Long id) {
        Manejo entidade =
                manejoRepository
                        .findByManejoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Manejo não encontrado nesta fazenda."));

        return entidade;
    }

    private ManejoDTO.Response toResponse(Manejo entidade) {
        return new ManejoDTO.Response(
                entidade.getManejoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getSafra() == null ? null : entidade.getSafra().getSafraId(),
                entidade.getOperacao(),
                entidade.getDtaOperacao(),
                entidade.getResponsavel() == null ? null : entidade.getResponsavel().getFuncionarioId());
    }

    private void aplicarRequest(Manejo entidade, ManejoDTO.Request request) {
        entidade.setSafra(
                request.codSafra() == null
                        ? null
                        : safraRepository
                                .findById(request.codSafra())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(() -> erro("Safra inexistente ou de outra fazenda.")));
        entidade.setOperacao(request.operacao().trim());
        entidade.setDtaOperacao(request.dtaOperacao());
        entidade.setResponsavel(
                request.codResponsavel() == null
                        ? null
                        : funcionarioRepository
                                .findById(request.codResponsavel())
                                .filter(Funcionario::isAtivo)
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () ->
                                                erro(
                                                        "Funcionario inexistente ou de outra"
                                                            + " fazenda.")));
        if (entidade.getSafra().getStatus().equals("ENCERRADA")
                || entidade.getDtaOperacao().isBefore(entidade.getSafra().getDtaInicio()))
            throw erro("Manejo fora do ciclo da safra.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ManejoDTO.Response cadastrar(ManejoDTO.Request request) {
        contexto.bloquearFazenda();

        Manejo entidade = new Manejo();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = manejoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Manejo", entidade.getManejoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<ManejoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return manejoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ManejoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<Map<String, Object>> opcoes(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500) throw erro("Paginação inválida.");
        return manejoRepository.findByFazenda_FazendaId(contexto.codFazenda(),
                PageRequest.of(pagina, tamanho, org.springframework.data.domain.Sort.by("manejoId")))
                .stream().map(e -> Map.<String,Object>of("manejoId", e.getManejoId(),
                        "operacao", e.getOperacao())).toList();
    }
}

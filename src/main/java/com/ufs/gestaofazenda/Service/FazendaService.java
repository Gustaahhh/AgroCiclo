package com.ufs.gestaofazenda.Service;

import com.ufs.gestaofazenda.Config.ContextoUsuario;
import com.ufs.gestaofazenda.DTO.*;
import com.ufs.gestaofazenda.Entity.*;
import com.ufs.gestaofazenda.Repository.*;

import lombok.RequiredArgsConstructor;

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
public class FazendaService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final FazendaRepository fazendaRepository;
    private final UsuarioRepository usuarioRepository;

    private Fazenda buscarEntidade(Long id) {
        Fazenda entidade =
                fazendaRepository
                        .findById(id)
                        .filter(
                                f ->
                                        contexto.usuario().getFazendas().stream()
                                                .anyMatch(v -> v.getFazendaId().equals(id)))
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Fazenda não encontrado nesta fazenda."));

        return entidade;
    }

    private FazendaDTO.Response toResponse(Fazenda entidade) {
        return new FazendaDTO.Response(
                entidade.getFazendaId(),
                entidade.getNome(),
                entidade.getAreaHectares(),
                entidade.getLocalizacao(),
                entidade.getResponsavel(),
                entidade.isAtiva(),
                entidade.getDtaCadastro());
    }

    private void aplicarRequest(Fazenda entidade, FazendaDTO.Request request) {
        entidade.setNome(request.nome().trim());
        entidade.setAreaHectares(request.areaHectares());
        entidade.setLocalizacao(request.localizacao().trim());
        entidade.setResponsavel(request.responsavel().trim());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public FazendaDTO.Response cadastrar(FazendaDTO.Request request) {
        contexto.bloquearFazenda();

        Fazenda entidade = new Fazenda();

        aplicarRequest(entidade, request);
        entidade = fazendaRepository.saveAndFlush(entidade);
        Usuario usuario = contexto.usuario();
        usuario.getFazendas().add(entidade);
        auditoriaService.registrar("INCLUSAO", "Fazenda", entidade.getFazendaId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<FazendaDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return contexto.usuario().getFazendas().stream()
                .sorted(Comparator.comparing(Fazenda::getFazendaId))
                .skip((long) pagina * tamanho).limit(tamanho)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public FazendaDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public FazendaDTO.Response atualizar(Long id, FazendaDTO.Request request) {
        contexto.bloquearFazenda();
        Fazenda entidade = buscarEntidade(id);
        aplicarRequest(entidade, request);
        entidade = fazendaRepository.saveAndFlush(entidade);
        auditoriaService.registrar("ALTERACAO", "Fazenda", id);
        return toResponse(entidade);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void alterarSituacao(Long id, boolean ativo) {
        contexto.bloquearFazenda();
        Fazenda entidade = buscarEntidade(id);
        fazendaRepository.bloquear(id).orElseThrow();
        if (entidade.isAtiva() == ativo) return;
        if (!ativo && usuarioRepository.findDistinctByFazendas_FazendaId(id).stream()
                .filter(u -> u.isAtivo() && u.getPerfil() == Perfil.PROPRIETARIO)
                .anyMatch(u -> u.getFazendas().stream()
                        .noneMatch(f -> f.isAtiva() && !f.getFazendaId().equals(id)))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Mantenha pelo menos uma fazenda ativa para cada proprietário.");
        }
        entidade.setAtiva(ativo);
        auditoriaService.registrar(ativo ? "REATIVACAO" : "DESATIVACAO", "Fazenda", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void excluir(Long id) {
        contexto.bloquearFazenda();
        Fazenda entidade = buscarEntidade(id);
        fazendaRepository.delete(entidade);
        fazendaRepository.flush();
        auditoriaService.registrar("EXCLUSAO", "Fazenda", id);
    }
}

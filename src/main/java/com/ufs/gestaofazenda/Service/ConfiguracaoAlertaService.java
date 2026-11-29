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
public class ConfiguracaoAlertaService {
    private final AuditoriaService auditoriaService;
    private final ConfiguracaoAlertaRepository configuracaoAlertaRepository;
    private final ContextoUsuario contexto;

    private ConfiguracaoAlerta buscarEntidade(Long id) {
        ConfiguracaoAlerta entidade =
                configuracaoAlertaRepository
                        .findByConfiguracaoAlertaIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "ConfiguracaoAlerta não encontrado nesta"
                                                    + " fazenda."));

        return entidade;
    }

    private ConfiguracaoAlertaDTO.Response toResponse(
            ConfiguracaoAlerta entidade) {
        return new ConfiguracaoAlertaDTO.Response(
                entidade.getConfiguracaoAlertaId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getDiasVacina(),
                entidade.getDiasValidade(),
                entidade.getDiasManutencao(),
                entidade.getMargemHoras(),
                entidade.getMargemKm(),
                entidade.isAtivo());
    }

    private void aplicarRequest(
            ConfiguracaoAlerta entidade, ConfiguracaoAlertaDTO.Request request) {
        entidade.setDiasVacina(request.diasVacina());
        entidade.setDiasValidade(request.diasValidade());
        entidade.setDiasManutencao(request.diasManutencao());
        entidade.setMargemHoras(request.margemHoras());
        entidade.setMargemKm(request.margemKm());
        if (configuracaoAlertaRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        c ->
                                !Objects.equals(
                                        c.getConfiguracaoAlertaId(),
                                        entidade.getConfiguracaoAlertaId())))
            throw erro("Configuração já cadastrada; utilize atualizar.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ConfiguracaoAlertaDTO.Response cadastrar(
            ConfiguracaoAlertaDTO.Request request) {
        contexto.bloquearFazenda();

        ConfiguracaoAlerta entidade = new ConfiguracaoAlerta();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = configuracaoAlertaRepository.saveAndFlush(entidade);

        auditoriaService.registrar(
                "INCLUSAO", "ConfiguracaoAlerta", entidade.getConfiguracaoAlertaId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<ConfiguracaoAlertaDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return configuracaoAlertaRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ConfiguracaoAlertaDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ConfiguracaoAlertaDTO.Response atualizar(
            Long id, ConfiguracaoAlertaDTO.Request request) {
        contexto.bloquearFazenda();
        ConfiguracaoAlerta entidade = buscarEntidade(id);
        aplicarRequest(entidade, request);
        entidade = configuracaoAlertaRepository.saveAndFlush(entidade);
        auditoriaService.registrar("ALTERACAO", "ConfiguracaoAlerta", id);
        return toResponse(entidade);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void alterarSituacao(Long id, boolean ativo) {
        contexto.bloquearFazenda();
        ConfiguracaoAlerta entidade = buscarEntidade(id);
        if (entidade.isAtivo() == ativo) return;
        entidade.setAtivo(ativo);
        auditoriaService.registrar(ativo ? "REATIVACAO" : "DESATIVACAO", "ConfiguracaoAlerta", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void excluir(Long id) {
        contexto.bloquearFazenda();
        ConfiguracaoAlerta entidade = buscarEntidade(id);
        configuracaoAlertaRepository.delete(entidade);
        configuracaoAlertaRepository.flush();
        auditoriaService.registrar("EXCLUSAO", "ConfiguracaoAlerta", id);
    }
}

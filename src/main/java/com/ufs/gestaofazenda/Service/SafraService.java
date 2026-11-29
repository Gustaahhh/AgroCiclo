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
public class SafraService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final SafraRepository safraRepository;
    private final TalhaoRepository talhaoRepository;

    private Safra buscarEntidade(Long id) {
        Safra entidade =
                safraRepository
                        .findBySafraIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Safra não encontrado nesta fazenda."));

        return entidade;
    }

    private SafraDTO.Response toResponse(Safra entidade) {
        return new SafraDTO.Response(
                entidade.getSafraId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getTalhao() == null ? null : entidade.getTalhao().getTalhaoId(),
                entidade.getIdentificacao(),
                entidade.getCultura(),
                entidade.getVariedade(),
                entidade.getDtaInicio(),
                entidade.getDtaFimPrevista(),
                entidade.getAreaPlantadaHa(),
                entidade.getStatus(),
                entidade.getObservacoes());
    }

    private void aplicarRequest(Safra entidade, SafraDTO.Request request) {
        entidade.setTalhao(
                request.codTalhao() == null
                        ? null
                        : talhaoRepository
                                .findById(request.codTalhao())
                                .filter(Talhao::isAtivo)
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Talhao inexistente ou de outra fazenda.")));
        entidade.setIdentificacao(request.identificacao().trim());
        entidade.setCultura(request.cultura().trim());
        entidade.setVariedade(request.variedade());
        entidade.setDtaInicio(request.dtaInicio());
        entidade.setDtaFimPrevista(request.dtaFimPrevista());
        entidade.setAreaPlantadaHa(request.areaPlantadaHa());
        entidade.setObservacoes(request.observacoes());
        if (entidade.getAreaPlantadaHa().compareTo(entidade.getTalhao().getAreaHectares()) > 0)
            throw erro("Área plantada excede a área do talhão.");
        if (entidade.getDtaFimPrevista() != null
                && entidade.getDtaFimPrevista().isBefore(entidade.getDtaInicio()))
            throw erro("Data final anterior à inicial.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public SafraDTO.Response cadastrar(SafraDTO.Request request) {
        contexto.bloquearFazenda();
        if (safraRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        e ->
                                e.getIdentificacao()
                                        .equalsIgnoreCase(request.identificacao().trim())))
            throw erro("Safra já cadastrado.");
        Safra entidade = new Safra();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = safraRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Safra", entidade.getSafraId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<SafraDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return safraRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public SafraDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<Map<String, Object>> opcoes(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500) throw erro("Paginação inválida.");
        return safraRepository.findByFazenda_FazendaId(contexto.codFazenda(),
                PageRequest.of(pagina, tamanho, org.springframework.data.domain.Sort.by("safraId")))
                .stream().map(e -> Map.<String,Object>of("safraId", e.getSafraId(),
                        "identificacao", e.getIdentificacao())).toList();
    }
}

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
public class ProducaoColheitaService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final EtapaCultivoRepository etapaCultivoRepository;
    private final ProducaoColheitaRepository producaoColheitaRepository;
    private final SafraRepository safraRepository;

    private ProducaoColheita buscarEntidade(Long id) {
        ProducaoColheita entidade =
                producaoColheitaRepository
                        .findByProducaoColheitaIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "ProducaoColheita não encontrado nesta fazenda."));

        return entidade;
    }

    private ProducaoColheitaDTO.Response toResponse(
            ProducaoColheita entidade) {
        return new ProducaoColheitaDTO.Response(
                entidade.getProducaoColheitaId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getSafra() == null ? null : entidade.getSafra().getSafraId(),
                entidade.getDtaOperacao(),
                entidade.getQuantidade(),
                entidade.getUnidade(),
                entidade.getJustificativaPerda(),
                entidade.isParcial());
    }

    private void aplicarRequest(
            ProducaoColheita entidade, ProducaoColheitaDTO.Request request) {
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
        entidade.setDtaOperacao(request.dtaOperacao());
        entidade.setQuantidade(request.quantidade());
        entidade.setUnidade(request.unidade().trim());
        entidade.setJustificativaPerda(request.justificativaPerda());
        entidade.setParcial(request.parcial());
        Safra safra = safraRepository.bloquear(entidade.getSafra().getSafraId()).orElseThrow();
        if (!safra.getStatus().equals("COLHEITA"))
            throw erro("Colheita não iniciada ou encerrada.");
        LocalDate inicio =
                etapaCultivoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                        .filter(
                                e ->
                                        e.getSafra().getSafraId().equals(safra.getSafraId())
                                                && e.getEtapa().equals("COLHEITA"))
                        .map(EtapaCultivo::getDtaOperacao)
                        .findFirst()
                        .orElseThrow();
        if (entidade.getDtaOperacao().isBefore(inicio))
            throw erro("Data anterior ao início da colheita.");
        var anteriores =
                producaoColheitaRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                        .filter(p -> p.getSafra().getSafraId().equals(safra.getSafraId()))
                        .toList();
        if (anteriores.stream().anyMatch(p -> p.getQuantidade().signum() == 0))
            throw erro("Perda total já registrada.");
        if (anteriores.stream().anyMatch(p -> !p.getUnidade().equals(entidade.getUnidade())))
            throw erro("Unidade incompatível.");
        if (entidade.getQuantidade().signum() == 0
                && (!anteriores.isEmpty()
                        || entidade.getJustificativaPerda() == null
                        || entidade.getJustificativaPerda().isBlank()))
            throw erro("Perda total exige justificativa e ausência de produção positiva.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ProducaoColheitaDTO.Response cadastrar(
            ProducaoColheitaDTO.Request request) {
        contexto.bloquearFazenda();

        ProducaoColheita entidade = new ProducaoColheita();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = producaoColheitaRepository.saveAndFlush(entidade);

        auditoriaService.registrar(
                "INCLUSAO", "ProducaoColheita", entidade.getProducaoColheitaId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<ProducaoColheitaDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return producaoColheitaRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ProducaoColheitaDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

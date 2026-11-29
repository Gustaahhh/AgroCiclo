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
public class ProducaoPecuariaService {
    private final AnimalRepository animalRepository;
    private final AuditoriaService auditoriaService;
    private final CarenciaService carenciaService;
    private final ContextoUsuario contexto;
    private final LoteRepository loteRepository;
    private final ProducaoPecuariaRepository producaoPecuariaRepository;
    private final RebanhoService rebanhoService;

    private ProducaoPecuaria buscarEntidade(Long id) {
        ProducaoPecuaria entidade =
                producaoPecuariaRepository
                        .findByProducaoPecuariaIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "ProducaoPecuaria não encontrado nesta fazenda."));

        return entidade;
    }

    private ProducaoPecuariaDTO.Response toResponse(
            ProducaoPecuaria entidade) {
        return new ProducaoPecuariaDTO.Response(
                entidade.getProducaoPecuariaId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getAnimal() == null ? null : entidade.getAnimal().getAnimalId(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getProduto(),
                entidade.getDtaOperacao(),
                entidade.getQuantidade(),
                entidade.getUnidade(),
                entidade.getDestinacao(),
                entidade.getAvisoCarencia());
    }

    private void aplicarRequest(
            ProducaoPecuaria entidade, ProducaoPecuariaDTO.Request request) {
        entidade.setAnimal(
                request.codAnimal() == null
                        ? null
                        : animalRepository
                                .findById(request.codAnimal())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Animal inexistente ou de outra fazenda.")));
        entidade.setLote(
                request.codLote() == null
                        ? null
                        : loteRepository
                                .findById(request.codLote())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(() -> erro("Lote inexistente ou de outra fazenda.")));
        entidade.setProduto(request.produto().trim());
        entidade.setDtaOperacao(request.dtaOperacao());
        entidade.setQuantidade(request.quantidade());
        entidade.setUnidade(request.unidade().trim());
        entidade.setDestinacao(request.destinacao());
        if ((entidade.getAnimal() == null) == (entidade.getLote() == null))
            throw erro("Informe animal ou lote.");
        if (entidade.getAnimal() != null)
            entidade.setLote(
                    rebanhoService.loteNaData(entidade.getAnimal(), entidade.getDtaOperacao()));
        RebanhoService.exigirLoteNaData(entidade.getLote(), entidade.getDtaOperacao());
        if (entidade.getDtaOperacao().isBefore(entidade.getLote().getDtaFormacao()))
            throw erro("Data anterior ao lote.");
        if (Set.of("CONSUMO", "VENDA")
                .contains(entidade.getDestinacao() == null ? "" : entidade.getDestinacao()))
            entidade.setAvisoCarencia(
                    carenciaService.aviso(null, entidade.getLote(), entidade.getDtaOperacao()));
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public ProducaoPecuariaDTO.Response cadastrar(
            ProducaoPecuariaDTO.Request request) {
        contexto.bloquearFazenda();

        ProducaoPecuaria entidade = new ProducaoPecuaria();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = producaoPecuariaRepository.saveAndFlush(entidade);

        auditoriaService.registrar(
                "INCLUSAO", "ProducaoPecuaria", entidade.getProducaoPecuariaId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<ProducaoPecuariaDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return producaoPecuariaRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public ProducaoPecuariaDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

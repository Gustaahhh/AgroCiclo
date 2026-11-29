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
public class PesagemService {
    private final AnimalRepository animalRepository;
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final LoteRepository loteRepository;
    private final PesagemRepository pesagemRepository;
    private final RebanhoService rebanhoService;

    private Pesagem buscarEntidade(Long id) {
        Pesagem entidade =
                pesagemRepository
                        .findByPesagemIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Pesagem não encontrado nesta fazenda."));

        return entidade;
    }

    private PesagemDTO.Response toResponse(Pesagem entidade) {
        return new PesagemDTO.Response(
                entidade.getPesagemId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getAnimal() == null ? null : entidade.getAnimal().getAnimalId(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getDtaPesagem(),
                entidade.getPeso(),
                entidade.getComposicao(),
                entidade.getObservacao());
    }

    private void aplicarRequest(Pesagem entidade, PesagemDTO.Request request) {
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
        entidade.setDtaPesagem(request.dtaPesagem());
        entidade.setPeso(request.peso());
        entidade.setObservacao(request.observacao());
        if ((entidade.getAnimal() == null) == (entidade.getLote() == null))
            throw erro("Informe somente animal ou lote.");
        if (entidade.getAnimal() != null) {
            entidade.setLote(
                    rebanhoService.loteNaData(entidade.getAnimal(), entidade.getDtaPesagem()));
            entidade.setComposicao(entidade.getAnimal().getAnimalId().toString());
        } else {
            var membros = rebanhoService.composicaoOperacional(entidade.getLote(), entidade.getDtaPesagem());
            if (membros.isEmpty()) throw erro("Lote sem animais na data.");
            entidade.setComposicao(
                    membros.stream()
                            .map(Object::toString)
                            .collect(java.util.stream.Collectors.joining(",")));
        }
        RebanhoService.exigirLoteNaData(entidade.getLote(), entidade.getDtaPesagem());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public PesagemDTO.Response cadastrar(PesagemDTO.Request request) {
        contexto.bloquearFazenda();

        Pesagem entidade = new Pesagem();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = pesagemRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Pesagem", entidade.getPesagemId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<PesagemDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return pesagemRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public PesagemDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<PesagemDTO.Response> evolucao(
            Long codAnimal, Long codLote, LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio) || (codAnimal == null) == (codLote == null))
            throw erro("Informe período e somente animal ou lote.");
        if (codAnimal != null
                && animalRepository
                        .findByAnimalIdAndFazenda_FazendaId(codAnimal, contexto.codFazenda())
                        .isEmpty()) throw erro("Animal não autorizado.");
        if (codLote != null
                && loteRepository
                        .findByLoteIdAndFazenda_FazendaId(codLote, contexto.codFazenda())
                        .isEmpty()) throw erro("Lote não autorizado.");
        return pesagemRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .filter(p -> !p.getDtaPesagem().isBefore(inicio) && !p.getDtaPesagem().isAfter(fim))
                .filter(
                        p ->
                                codAnimal != null
                                        ? p.getAnimal() != null
                                                && p.getAnimal().getAnimalId().equals(codAnimal)
                                        : p.getAnimal() == null
                                                && p.getLote() != null
                                                && p.getLote().getLoteId().equals(codLote))
                .sorted(Comparator.comparing(Pesagem::getDtaPesagem))
                .map(this::toResponse)
                .toList();
    }
}

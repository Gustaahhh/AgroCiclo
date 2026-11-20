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
public class AgendamentoSanitarioService {
    private final AgendamentoSanitarioRepository agendamentoSanitarioRepository;
    private final AnimalRepository animalRepository;
    private final AuditoriaService auditoriaService;
    private final CalendarioSanitarioRepository calendarioSanitarioRepository;
    private final ContextoUsuario contexto;
    private final FuncionarioRepository funcionarioRepository;
    private final LoteRepository loteRepository;
    private final RebanhoService rebanhoService;

    private AgendamentoSanitario buscarEntidade(Long id) {
        AgendamentoSanitario entidade =
                agendamentoSanitarioRepository
                        .findByAgendamentoSanitarioIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "AgendamentoSanitario não encontrado nesta"
                                                    + " fazenda."));

        return entidade;
    }

    private AgendamentoSanitarioDTO.Response toResponse(
            AgendamentoSanitario entidade) {
        return new AgendamentoSanitarioDTO.Response(
                entidade.getAgendamentoSanitarioId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getCalendario() == null ? null : entidade.getCalendario().getCalendarioSanitarioId(),
                entidade.getAnimal() == null ? null : entidade.getAnimal().getAnimalId(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getResponsavel() == null ? null : entidade.getResponsavel().getFuncionarioId(),
                entidade.getDtaPrevista(),
                entidade.isConcluido());
    }

    private void aplicarRequest(
            AgendamentoSanitario entidade,
            AgendamentoSanitarioDTO.Request request) {
        entidade.setCalendario(
                request.codCalendario() == null
                        ? null
                        : calendarioSanitarioRepository
                                .findById(request.codCalendario())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () ->
                                                erro(
                                                        "CalendarioSanitario inexistente ou de"
                                                            + " outra fazenda.")));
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
        entidade.setDtaPrevista(request.dtaPrevista());
        if ((entidade.getAnimal() == null) == (entidade.getLote() == null))
            throw erro("Informe somente animal ou lote.");
        CalendarioSanitario calendario = entidade.getCalendario();
        Lote alvo =
                entidade.getAnimal() == null
                        ? entidade.getLote()
                        : entidade.getAnimal().getLoteAtual();
        if (entidade.getAnimal() != null && !entidade.getAnimal().isAtivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Animal baixado não pode ser agendado.");
        }
        RebanhoService.exigirLoteAtivo(alvo);
        if (calendario.getLote() != null
                && !calendario.getLote().getLoteId().equals(alvo.getLoteId()))
            throw erro("Calendário de outro lote.");
        if (calendario.getEspecie() != null && !calendario.getEspecie().isBlank()) {
            if (entidade.getAnimal() != null
                    && !calendario.getEspecie().equalsIgnoreCase(entidade.getAnimal().getEspecie()))
                throw erro("Espécie incompatível.");
        }
        if (calendario.getDtaPrevista() != null
                && !entidade.getDtaPrevista().equals(calendario.getDtaPrevista()))
            throw erro("Data diverge do calendário técnico.");
        if (entidade.getAnimal() == null
                && calendario.getEspecie() != null
                && !calendario.getEspecie().isBlank()) {
            var membros = rebanhoService.composicaoOperacional(entidade.getLote(), LocalDate.now());
            if (membros.isEmpty()
                    || membros.stream()
                            .map(animalRepository::findById)
                            .map(Optional::orElseThrow)
                            .anyMatch(
                                    a -> !a.getEspecie().equalsIgnoreCase(calendario.getEspecie())))
                throw erro("Espécie do lote não corresponde ao calendário.");
        }
        var anteriores =
                agendamentoSanitarioRepository
                        .findByFazenda_FazendaId(contexto.codFazenda())
                        .stream()
                        .filter(
                                a ->
                                        a.getCalendario()
                                                .getCalendarioSanitarioId()
                                                .equals(calendario.getCalendarioSanitarioId()))
                        .filter(
                                a ->
                                        Objects.equals(
                                                        a.getAnimal() == null
                                                                ? null
                                                                : a.getAnimal().getAnimalId(),
                                                        entidade.getAnimal() == null
                                                                ? null
                                                                : entidade.getAnimal()
                                                                        .getAnimalId())
                                                && Objects.equals(
                                                        a.getLote() == null
                                                                ? null
                                                                : a.getLote().getLoteId(),
                                                        entidade.getLote() == null
                                                                ? null
                                                                : entidade.getLote().getLoteId()))
                        .toList();
        if (anteriores.stream().anyMatch(a -> a.getDtaPrevista().equals(entidade.getDtaPrevista())))
            throw erro("Agendamento já existe nesta data.");
        if (calendario.getIntervaloDias() != null && !anteriores.isEmpty()) {
            LocalDate ultima =
                    anteriores.stream()
                            .map(AgendamentoSanitario::getDtaPrevista)
                            .max(LocalDate::compareTo)
                            .orElseThrow();
            if (!entidade.getDtaPrevista().equals(ultima.plusDays(calendario.getIntervaloDias())))
                throw erro("Data diverge do intervalo técnico registrado.");
        }
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public AgendamentoSanitarioDTO.Response cadastrar(
            AgendamentoSanitarioDTO.Request request) {
        contexto.bloquearFazenda();

        AgendamentoSanitario entidade = new AgendamentoSanitario();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = agendamentoSanitarioRepository.saveAndFlush(entidade);

        auditoriaService.registrar(
                "INCLUSAO", "AgendamentoSanitario", entidade.getAgendamentoSanitarioId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<AgendamentoSanitarioDTO.Response> listar(
            int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return agendamentoSanitarioRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public AgendamentoSanitarioDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<Map<String, Object>> opcoes(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500) throw erro("Paginação inválida.");
        return agendamentoSanitarioRepository.findByFazenda_FazendaId(contexto.codFazenda(),
                PageRequest.of(pagina, tamanho, org.springframework.data.domain.Sort.by("agendamentoSanitarioId")))
                .stream().map(e -> Map.<String,Object>of("agendamentoSanitarioId", e.getAgendamentoSanitarioId(),
                        "dtaPrevista", e.getDtaPrevista())).toList();
    }
}

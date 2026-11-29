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
public class AplicacaoService {
    private final AgendamentoSanitarioRepository agendamentoSanitarioRepository;
    private final AnimalRepository animalRepository;
    private final AplicacaoRepository aplicacaoRepository;
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final FuncionarioRepository funcionarioRepository;
    private final LoteRepository loteRepository;
    private final ManejoRepository manejoRepository;
    private final MovimentacaoEstoqueService movimentacaoEstoqueService;
    private final PartidaEstoqueRepository partidaEstoqueRepository;
    private final RebanhoService rebanhoService;
    private final SafraRepository safraRepository;
    private final TarefaRepository tarefaRepository;

    private Aplicacao buscarEntidade(Long id) {
        Aplicacao entidade =
                aplicacaoRepository
                        .findByAplicacaoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Aplicacao não encontrado nesta fazenda."));

        return entidade;
    }

    private AplicacaoDTO.Response toResponse(Aplicacao entidade) {
        return new AplicacaoDTO.Response(
                entidade.getAplicacaoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getPartida() == null ? null : entidade.getPartida().getPartidaEstoqueId(),
                entidade.getSafra() == null ? null : entidade.getSafra().getSafraId(),
                entidade.getAnimal() == null ? null : entidade.getAnimal().getAnimalId(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getTarefa() == null ? null : entidade.getTarefa().getTarefaId(),
                entidade.getManejo() == null ? null : entidade.getManejo().getManejoId(),
                entidade.getAgendamento() == null ? null : entidade.getAgendamento().getAgendamentoSanitarioId(),
                entidade.getDtaOperacao(),
                entidade.getQuantidade(),
                entidade.getUnidade(),
                entidade.getResponsavel() == null ? null : entidade.getResponsavel().getFuncionarioId(),
                entidade.getDosagem(),
                entidade.getOrientacaoTecnica(),
                entidade.getCarenciaDias(),
                contexto.proprietario() ? entidade.getCusto() : null,
                entidade.getReferencia());
    }

    private void aplicarRequest(
            Aplicacao entidade, AplicacaoDTO.Request request) {
        entidade.setPartida(
                request.codPartida() == null
                        ? null
                        : partidaEstoqueRepository
                                .findById(request.codPartida())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () ->
                                                erro(
                                                        "PartidaEstoque inexistente ou de outra"
                                                            + " fazenda.")));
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
        entidade.setTarefa(
                request.codTarefa() == null
                        ? null
                        : tarefaRepository
                                .findById(request.codTarefa())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Tarefa inexistente ou de outra fazenda.")));
        entidade.setManejo(
                request.codManejo() == null
                        ? null
                        : manejoRepository
                                .findById(request.codManejo())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Manejo inexistente ou de outra fazenda.")));
        entidade.setAgendamento(
                request.codAgendamento() == null
                        ? null
                        : agendamentoSanitarioRepository
                                .findById(request.codAgendamento())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () ->
                                                erro(
                                                        "AgendamentoSanitario inexistente ou de"
                                                            + " outra fazenda.")));
        entidade.setDtaOperacao(request.dtaOperacao());
        if (!entidade.getPartida().getItem().isAtivo()) throw erro("Item inativo.");
        entidade.setQuantidade(request.quantidade());
        entidade.setUnidade(request.unidade().trim());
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
        entidade.setDosagem(request.dosagem());
        entidade.setOrientacaoTecnica(request.orientacaoTecnica());
        entidade.setCarenciaDias(request.carenciaDias());
        entidade.setReferencia(request.referencia().trim());
        if (aplicacaoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(a -> a.getReferencia().equals(entidade.getReferencia())))
            throw erro("Aplicação já registrada para esta referência.");
        String categoria = entidade.getPartida().getItem().getCategoria();
        boolean sanitaria = categoria.equals("VACINA") || categoria.equals("MEDICAMENTO");
        if (entidade.getAnimal() != null) {
            if (entidade.getLote() != null || entidade.getSafra() != null)
                throw erro("Informe somente um destino.");
            entidade.setLote(
                    rebanhoService.loteNaData(entidade.getAnimal(), entidade.getDtaOperacao()));
        }
        if ((entidade.getSafra() == null) == (entidade.getLote() == null))
            throw erro("Informe safra ou lote.");
        RebanhoService.exigirLoteNaData(entidade.getLote(), entidade.getDtaOperacao());
        validarDestino(entidade.getSafra(), entidade.getLote(), entidade.getTarefa());
        if (sanitaria
                && (entidade.getLote() == null
                        || entidade.getDosagem() == null
                        || entidade.getDosagem().isBlank()))
            throw erro("Aplicação sanitária exige animal/lote e dosagem registrada.");
        if (categoria.equals("RACAO") && entidade.getLote() == null)
            throw erro("Ração exige lote.");
        if ((categoria.equals("INSUMO") || categoria.equals("DEFENSIVO"))
                && entidade.getSafra() == null) throw erro("Insumo agrícola exige safra.");
        if (categoria.equals("DEFENSIVO")
                && (entidade.getOrientacaoTecnica() == null
                        || entidade.getOrientacaoTecnica().isBlank()))
            throw erro("Defensivo exige orientação técnica registrada.");
        if (entidade.getSafra() != null
                && entidade.getDtaOperacao().isBefore(entidade.getSafra().getDtaInicio()))
            throw erro("Data anterior à safra.");
        if (entidade.getLote() != null
                && entidade.getDtaOperacao().isBefore(entidade.getLote().getDtaFormacao()))
            throw erro("Data anterior ao lote.");
        if (entidade.getManejo() != null
                && (entidade.getSafra() == null
                        || !entidade.getManejo()
                                .getSafra()
                                .getSafraId()
                                .equals(entidade.getSafra().getSafraId())))
            throw erro("Manejo incompatível.");
        if (entidade.getAgendamento() != null) {
            AgendamentoSanitario agendamento =
                    agendamentoSanitarioRepository
                            .bloquear(entidade.getAgendamento().getAgendamentoSanitarioId())
                            .orElseThrow();
            if (agendamento.isConcluido())
                throw erro("Agendamento já concluído; consulte a aplicação existente.");
            if (!sanitaria
                    || !agendamento
                            .getCalendario()
                            .getProduto()
                            .getItemEstoqueId()
                            .equals(entidade.getPartida().getItem().getItemEstoqueId())
                    || (agendamento.getAnimal() != null
                            && (entidade.getAnimal() == null
                                    || !agendamento
                                            .getAnimal()
                                            .getAnimalId()
                                            .equals(entidade.getAnimal().getAnimalId())))
                    || (agendamento.getLote() != null
                            && !agendamento
                                    .getLote()
                                    .getLoteId()
                                    .equals(entidade.getLote().getLoteId())))
                throw erro("Agendamento incompatível.");
            agendamento.setConcluido(true);
        }
        var movimento = new MovimentacaoEstoqueDTO.Request(
                entidade.getPartida().getPartidaEstoqueId(),
                "USO",
                entidade.getQuantidade(),
                entidade.getDtaOperacao(),
                sanitaria ? "Aplicação sanitária" : "Aplicação agrícola/ração",
                entidade.getSafra() == null ? null : entidade.getSafra().getSafraId(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getTarefa() == null ? null : entidade.getTarefa().getTarefaId(),
                "APLICACAO:" + entidade.getReferencia(),
                entidade.getResponsavel().getFuncionarioId(),
                entidade.getUnidade());
        var consumo = movimentacaoEstoqueService.consumirAplicacao(movimento);
        entidade.setCusto(consumo.getValorTotalOrigem());
    }

    private void validarDestino(Safra safra, Lote lote, Tarefa tarefa) {
        if (safra != null && lote != null) throw erro("Destinos simultâneos não permitidos.");
        if (tarefa != null) {
            if (safra != null
                    && (tarefa.getSafra() == null
                            || !safra.getSafraId().equals(tarefa.getSafra().getSafraId())))
                throw erro("Safra diverge da tarefa.");
            if (lote != null
                    && (tarefa.getLote() == null
                            || !lote.getLoteId().equals(tarefa.getLote().getLoteId())))
                throw erro("Lote diverge da tarefa.");
        }
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public AplicacaoDTO.Response cadastrar(AplicacaoDTO.Request request) {
        contexto.bloquearFazenda();

        Aplicacao entidade = new Aplicacao();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = aplicacaoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Aplicacao", entidade.getAplicacaoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<AplicacaoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return aplicacaoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public AplicacaoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

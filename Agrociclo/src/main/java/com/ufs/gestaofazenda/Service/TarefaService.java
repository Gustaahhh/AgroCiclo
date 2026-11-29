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
public class TarefaService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final FuncionarioRepository funcionarioRepository;
    private final LoteRepository loteRepository;
    private final SafraRepository safraRepository;
    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;

    private Tarefa buscarEntidade(Long id) {
        Tarefa entidade =
                tarefaRepository
                        .findByTarefaIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Tarefa não encontrado nesta fazenda."));
        if (contexto.operador()
                && !entidade.getExecutante()
                        .getFuncionarioId()
                        .equals(contexto.usuario().getFuncionario().getFuncionarioId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tarefa de outro Operador.");
        return entidade;
    }

    private TarefaDTO.Response toResponse(Tarefa entidade) {
        return new TarefaDTO.Response(
                entidade.getTarefaId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getExecutante() == null ? null : entidade.getExecutante().getFuncionarioId(),
                entidade.getSafra() == null ? null : entidade.getSafra().getSafraId(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getAtividade(),
                entidade.getLocal(),
                entidade.getDtaInicioPrevisto(),
                entidade.getDtaFimPrevisto(),
                entidade.getStatus(),
                entidade.getDtaInicioReal(),
                entidade.getDtaFimReal(),
                contexto.proprietario() ? entidade.getTaxaPreservada() : null,
                contexto.proprietario() ? entidade.getDuracaoHoras() : null,
                contexto.proprietario() ? entidade.getCustoMaoObra() : null,
                entidade.getObservacoes());
    }

    private void aplicarRequest(Tarefa entidade, TarefaDTO.Request request) {
        entidade.setExecutante(
                request.codExecutante() == null
                        ? null
                        : funcionarioRepository
                                .findById(request.codExecutante())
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
        entidade.setAtividade(request.atividade().trim());
        entidade.setLocal(request.local().trim());
        entidade.setDtaInicioPrevisto(request.dtaInicioPrevisto());
        entidade.setDtaFimPrevisto(request.dtaFimPrevisto());
        entidade.setObservacoes(request.observacoes());
        RebanhoService.exigirLoteAtivo(entidade.getLote());
        validarDestino(entidade.getSafra(), entidade.getLote(), null);
        if ((entidade.getSafra() == null) == (entidade.getLote() == null))
            throw erro("Tarefa exige safra ou lote.");
        Usuario operador =
                usuarioRepository.findAll().stream()
                        .filter(
                                u ->
                                        u.isAtivo()
                                                && u.getPerfil() == Perfil.OPERADOR
                                                && u.getFuncionario()
                                                        .getFuncionarioId()
                                                        .equals(
                                                                entidade.getExecutante()
                                                                        .getFuncionarioId()))
                        .findFirst()
                        .orElseThrow(() -> erro("Funcionário sem conta ativa de Operador."));
        funcionarioRepository.bloquear(entidade.getExecutante().getFuncionarioId()).orElseThrow();
        if (!entidade.getDtaFimPrevisto().isAfter(entidade.getDtaInicioPrevisto()))
            throw erro("Intervalo inválido.");
        if (tarefaRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        t ->
                                t.getExecutante()
                                                .getFuncionarioId()
                                                .equals(entidade.getExecutante().getFuncionarioId())
                                        && t.getDtaInicioPrevisto()
                                                .isBefore(entidade.getDtaFimPrevisto())
                                        && t.getDtaFimPrevisto()
                                                .isAfter(entidade.getDtaInicioPrevisto())))
            throw erro("Conflito de horário com tarefa atribuída.");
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
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public TarefaDTO.Response cadastrar(TarefaDTO.Request request) {
        contexto.bloquearFazenda();

        Tarefa entidade = new Tarefa();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = tarefaRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Tarefa", entidade.getTarefaId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<TarefaDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        Long codFazenda = contexto.codFazenda();
        var paginaSolicitada = PageRequest.of(pagina, tamanho,
                org.springframework.data.domain.Sort.by("tarefaId"));
        var tarefas = contexto.operador()
                ? tarefaRepository.findByFazenda_FazendaIdAndExecutante_FuncionarioId(
                        codFazenda, contexto.usuario().getFuncionario().getFuncionarioId(), paginaSolicitada)
                : tarefaRepository.findByFazenda_FazendaId(codFazenda, paginaSolicitada);
        return tarefas.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public TarefaDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','OPERADOR')")
    public TarefaDTO.Response concluir(
            Long id, ExecucaoTarefaDTO.Request request) {
        contexto.bloquearFazenda();
        Tarefa tarefa = buscarEntidade(id);
        if (tarefa.getStatus().equals("CONCLUIDA")) return toResponse(tarefa);
        if (!request.dtaFim().isAfter(request.dtaInicio())
                || request.dtaFim().isAfter(LocalDateTime.now()))
            throw erro("Intervalo real inválido.");
        tarefa.setDtaInicioReal(request.dtaInicio());
        tarefa.setDtaFimReal(request.dtaFim());
        BigDecimal duracao =
                BigDecimal.valueOf(
                                Duration.between(request.dtaInicio(), request.dtaFim())
                                        .toSeconds())
                        .divide(BigDecimal.valueOf(3600), 8, RoundingMode.HALF_UP);
        tarefa.setDuracaoHoras(duracao);
        tarefa.setTaxaPreservada(tarefa.getExecutante().getCustoHoraEfetivo());
        tarefa.setCustoMaoObra(
                duracao.multiply(tarefa.getTaxaPreservada()).setScale(4, RoundingMode.HALF_UP));
        tarefa.setObservacoes(request.observacoes());
        tarefa.setStatus("CONCLUIDA");
        auditoriaService.registrar("CONCLUSAO", "Tarefa", id);
        return toResponse(tarefa);
    }
}

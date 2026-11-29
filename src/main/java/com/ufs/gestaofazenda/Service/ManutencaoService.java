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
public class ManutencaoService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final LancamentoRepository lancamentoRepository;
    private final LancamentoService lancamentoService;
    private final LoteRepository loteRepository;
    private final ManutencaoRepository manutencaoRepository;
    private final MaquinaRepository maquinaRepository;
    private final PlanoManutencaoRepository planoManutencaoRepository;
    private final SafraRepository safraRepository;
    private final TarefaRepository tarefaRepository;

    private Manutencao buscarEntidade(Long id) {
        Manutencao entidade =
                manutencaoRepository
                        .findByManutencaoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Manutencao não encontrado nesta fazenda."));

        return entidade;
    }

    private ManutencaoDTO.Response toResponse(Manutencao entidade) {
        return new ManutencaoDTO.Response(
                entidade.getManutencaoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getMaquina() == null ? null : entidade.getMaquina().getMaquinaId(),
                entidade.getPlano() == null ? null : entidade.getPlano().getPlanoManutencaoId(),
                entidade.getTipo(),
                entidade.getServico(),
                entidade.getPecas(),
                entidade.getDtaOperacao(),
                entidade.getCusto(),
                entidade.getReferencia(),
                entidade.getSafra() == null ? null : entidade.getSafra().getSafraId(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getTarefa() == null ? null : entidade.getTarefa().getTarefaId(),
                entidade.getLancamento() == null ? null : entidade.getLancamento().getLancamentoId());
    }

    private void aplicarRequest(
            Manutencao entidade, ManutencaoDTO.Request request) {
        entidade.setMaquina(
                request.codMaquina() == null
                        ? null
                        : maquinaRepository
                                .findById(request.codMaquina())
                                .filter(Maquina::isAtivo)
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Maquina inexistente ou de outra fazenda.")));
        entidade.setPlano(
                request.codPlano() == null
                        ? null
                        : planoManutencaoRepository
                                .findById(request.codPlano())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () ->
                                                erro(
                                                        "PlanoManutencao inexistente ou de outra"
                                                            + " fazenda.")));
        entidade.setTipo(request.tipo().trim());
        entidade.setServico(request.servico().trim());
        entidade.setPecas(request.pecas());
        entidade.setDtaOperacao(request.dtaOperacao());
        entidade.setCusto(request.custo());
        entidade.setReferencia(request.referencia().trim());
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
        entidade.setLancamento(
                request.codLancamento() == null
                        ? null
                        : lancamentoRepository
                                .findById(request.codLancamento())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(
                                        () -> erro("Lancamento inexistente ou de outra fazenda.")));
        RebanhoService.exigirLoteNaData(entidade.getLote(), entidade.getDtaOperacao());
        validarDestino(entidade.getSafra(), entidade.getLote(), entidade.getTarefa());
        Maquina maquina =
                maquinaRepository.bloquear(entidade.getMaquina().getMaquinaId()).orElseThrow();
        if (entidade.getPlano() != null) {
            PlanoManutencao plano =
                    planoManutencaoRepository
                            .bloquear(entidade.getPlano().getPlanoManutencaoId())
                            .orElseThrow();
            if (plano.isConcluido())
                throw erro("Plano já concluído; consulte a manutenção existente.");
            if (!plano.getMaquina().getMaquinaId().equals(maquina.getMaquinaId())
                    || !entidade.getTipo().equals("PREVENTIVA")) throw erro("Plano incompatível.");
            plano.setConcluido(true);
        }
        if (entidade.getCusto().signum() > 0)
            entidade.setLancamento(
                    lancamentoService.origemMaquina(
                            entidade.getLancamento(),
                            entidade.getReferencia(),
                            "MANUTENCAO",
                            entidade.getCusto(),
                            entidade.getDtaOperacao(),
                            entidade.getSafra(),
                            entidade.getLote(),
                            entidade.getTarefa()));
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
    public ManutencaoDTO.Response cadastrar(ManutencaoDTO.Request request) {
        contexto.bloquearFazenda();

        Manutencao entidade = new Manutencao();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = manutencaoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Manutencao", entidade.getManutencaoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<ManutencaoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return manutencaoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public ManutencaoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

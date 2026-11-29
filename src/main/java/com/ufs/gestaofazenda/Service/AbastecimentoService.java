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
public class AbastecimentoService {
    private final AbastecimentoRepository abastecimentoRepository;
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final LancamentoRepository lancamentoRepository;
    private final LancamentoService lancamentoService;
    private final LoteRepository loteRepository;
    private final MaquinaRepository maquinaRepository;
    private final SafraRepository safraRepository;
    private final TarefaRepository tarefaRepository;

    private Abastecimento buscarEntidade(Long id) {
        Abastecimento entidade =
                abastecimentoRepository
                        .findByAbastecimentoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Abastecimento não encontrado nesta fazenda."));

        return entidade;
    }

    private AbastecimentoDTO.Response toResponse(Abastecimento entidade) {
        return new AbastecimentoDTO.Response(
                entidade.getAbastecimentoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getMaquina() == null ? null : entidade.getMaquina().getMaquinaId(),
                entidade.getDtaOperacao(),
                entidade.getLitros(),
                entidade.getCusto(),
                entidade.getLeitura(),
                entidade.getReferencia(),
                entidade.getSafra() == null ? null : entidade.getSafra().getSafraId(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getTarefa() == null ? null : entidade.getTarefa().getTarefaId(),
                entidade.getLancamento() == null ? null : entidade.getLancamento().getLancamentoId(),
                entidade.getMaquina() == null ? null : entidade.getMaquina().getUnidadeMedidor());
    }

    private void aplicarRequest(
            Abastecimento entidade, AbastecimentoDTO.Request request) {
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
        entidade.setDtaOperacao(request.dtaOperacao());
        entidade.setLitros(request.litros());
        entidade.setCusto(request.custo());
        entidade.setLeitura(request.leitura());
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
        if (!maquina.isAbastecivel()) throw erro("Máquina não abastecível.");
        LocalDate ultimaData =
                abastecimentoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                        .filter(a -> a.getMaquina().getMaquinaId().equals(maquina.getMaquinaId()))
                        .map(Abastecimento::getDtaOperacao)
                        .max(LocalDate::compareTo)
                        .orElse(null);
        if (ultimaData != null && entidade.getDtaOperacao().isBefore(ultimaData))
            throw erro("Data anterior ao último abastecimento.");
        if (maquina.getUnidadeMedidor() != null) {
            if (entidade.getLeitura() == null
                    || entidade.getLeitura().compareTo(maquina.getLeitura()) < 0
                    || (maquina.getDtaLeitura() != null
                            && entidade.getDtaOperacao().isBefore(maquina.getDtaLeitura())))
                throw erro("Leitura ou data incompatível.");
            maquina.setLeitura(entidade.getLeitura());
            maquina.setDtaLeitura(entidade.getDtaOperacao());
        } else if (entidade.getLeitura() != null) throw erro("Máquina sem medidor.");
        if (entidade.getCusto().signum() > 0)
            entidade.setLancamento(
                    lancamentoService.origemMaquina(
                            entidade.getLancamento(),
                            entidade.getReferencia(),
                            "ABASTECIMENTO",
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
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public AbastecimentoDTO.Response cadastrar(
            AbastecimentoDTO.Request request) {
        contexto.bloquearFazenda();

        Abastecimento entidade = new Abastecimento();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = abastecimentoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Abastecimento", entidade.getAbastecimentoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<AbastecimentoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return abastecimentoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public AbastecimentoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

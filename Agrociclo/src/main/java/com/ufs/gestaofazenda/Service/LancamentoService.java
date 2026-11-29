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
public class LancamentoService {
    private final AuditoriaService auditoriaService;
    private final CarenciaService carenciaService;
    private final ContextoUsuario contexto;
    private final LancamentoRepository lancamentoRepository;
    private final AbastecimentoRepository abastecimentoRepository;
    private final ManutencaoRepository manutencaoRepository;
    private final LoteRepository loteRepository;
    private final SafraRepository safraRepository;
    private final TarefaRepository tarefaRepository;
    private final ProducaoColheitaRepository producaoColheitaRepository;
    private final ProducaoPecuariaRepository producaoPecuariaRepository;

    private Lancamento buscarEntidade(Long id) {
        Lancamento entidade =
                lancamentoRepository
                        .findByLancamentoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Lancamento não encontrado nesta fazenda."));

        return entidade;
    }

    private LancamentoDTO.Response toResponse(Lancamento entidade) {
        return new LancamentoDTO.Response(
                entidade.getLancamentoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getTipo(),
                entidade.getDtaOperacao(),
                entidade.getDescricao(),
                entidade.getCategoria(),
                entidade.getReferencia(),
                entidade.getEmitente(),
                entidade.getValor(),
                entidade.getValorLiquidado(),
                entidade.getSafra() == null ? null : entidade.getSafra().getSafraId(),
                entidade.getLote() == null ? null : entidade.getLote().getLoteId(),
                entidade.getTarefa() == null ? null : entidade.getTarefa().getTarefaId(),
                entidade.getCodProducaoColheita(),
                entidade.getCodProducaoPecuaria(),
                entidade.getProduto(),
                entidade.isCompraEstoque(),
                entidade.getAvisoCarencia());
    }

    private void aplicarRequest(
            Lancamento entidade, LancamentoDTO.Request request) {
        entidade.setTipo(request.tipo().trim());
        entidade.setDtaOperacao(request.dtaOperacao());
        entidade.setDescricao(request.descricao().trim());
        entidade.setCategoria(request.categoria().trim());
        entidade.setReferencia(request.referencia().trim());
        entidade.setEmitente(request.emitente().trim());
        entidade.setValor(request.valor());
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
        validarDestino(entidade.getSafra(), entidade.getLote(), entidade.getTarefa());
        if (lancamentoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        l ->
                                l.getTipo().equals(entidade.getTipo())
                                        && l.getReferencia().equals(entidade.getReferencia())
                                        && l.getEmitente().equals(entidade.getEmitente())))
            throw erro("Origem financeira já registrada; consulte o lançamento existente.");
        if (entidade.getTipo().equals("RECEITA") && entidade.getCategoria().equalsIgnoreCase("VENDA")) {
            var venda = dadosVenda(request.codProducaoColheita(),request.codProducaoPecuaria(),request.dtaOperacao());
            if (request.codSafra()!=null && !Objects.equals(request.codSafra(),venda.codSafra()) || request.codLote()!=null && !Objects.equals(request.codLote(),venda.codLote())) throw erro("Destino incompatível com a produção selecionada.");
            if (entidade.getTarefa()!=null) throw erro("Venda da produção não deve ser vinculada a tarefa.");
            if (!Objects.equals(venda.aviso(),request.avisoConfirmado())) throw erro("Consulte e confirme o aviso de carência atualizado antes de registrar a venda.");
            entidade.setSafra(venda.codSafra()==null?null:safraRepository.findById(venda.codSafra()).orElseThrow());
            entidade.setLote(venda.codLote()==null?null:loteRepository.findById(venda.codLote()).orElseThrow());
            entidade.setProduto(venda.produto());
            entidade.setCodProducaoColheita(request.codProducaoColheita());
            entidade.setCodProducaoPecuaria(request.codProducaoPecuaria());
            entidade.setAvisoCarencia(venda.aviso());
        } else if (request.codProducaoColheita()!=null || request.codProducaoPecuaria()!=null) throw erro("Origem produtiva é aplicável somente à venda da produção.");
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
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public LancamentoDTO.Response cadastrar(LancamentoDTO.Request request) {
        contexto.bloquearFazenda();

        Lancamento entidade = new Lancamento();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = lancamentoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Lancamento", entidade.getLancamentoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public List<LancamentoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return lancamentoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public LancamentoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public String avisoCarencia(Long codSafra, Long codLote, LocalDate dtaOperacao) {
        if ((codSafra == null) == (codLote == null)) throw erro("Informe uma safra ou um lote de origem da venda.");
        if (dtaOperacao.isAfter(LocalDate.now())) throw erro("Data de venda futura.");
        Safra safra = codSafra == null ? null : safraRepository.findBySafraIdAndFazenda_FazendaId(codSafra, contexto.codFazenda())
                .orElseThrow(() -> erro("Safra inexistente ou de outra fazenda."));
        Lote lote = codLote == null ? null : loteRepository.findByLoteIdAndFazenda_FazendaId(codLote, contexto.codFazenda())
                .orElseThrow(() -> erro("Lote inexistente ou de outra fazenda."));
        return carenciaService.aviso(safra, lote, dtaOperacao);
    }

    public record DadosVenda(String produto, Long codSafra, Long codLote, String aviso) {}

    @Transactional(readOnly=true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public DadosVenda dadosVenda(Long colheita, Long pecuaria, LocalDate data) {
        if ((colheita==null)==(pecuaria==null) || data==null) throw erro("Selecione uma produção de origem e a data da receita.");
        if (colheita!=null) {
            var p=producaoColheitaRepository.findByProducaoColheitaIdAndFazenda_FazendaId(colheita,contexto.codFazenda()).orElseThrow(()->erro("Colheita não autorizada."));
            if(data.isBefore(p.getDtaOperacao()) || p.getQuantidade().signum()<=0) throw erro("Colheita sem produção disponível ou posterior à receita.");
            return new DadosVenda(p.getSafra().getCultura(),p.getSafra().getSafraId(),null,avisoCarencia(p.getSafra().getSafraId(),null,data));
        }
        var p=producaoPecuariaRepository.findByProducaoPecuariaIdAndFazenda_FazendaId(pecuaria,contexto.codFazenda()).orElseThrow(()->erro("Produção pecuária não autorizada."));
        if(data.isBefore(p.getDtaOperacao()) || p.getQuantidade().signum()<=0) throw erro("Produção sem quantidade disponível ou posterior à receita.");
        return new DadosVenda(p.getProduto(),null,p.getLote().getLoteId(),avisoCarencia(null,p.getLote().getLoteId(),data));
    }

    public void obrigacaoCompra(Compra compra) {
        Lancamento lancamento = new Lancamento();
        lancamento.setFazenda(compra.getFazenda());
        lancamento.setTipo("DESPESA");
        lancamento.setDtaOperacao(compra.getDtaOperacao());
        lancamento.setDescricao("Compra recebida");
        lancamento.setCategoria("COMPRA_ESTOQUE");
        lancamento.setReferencia(compra.getReferencia());
        lancamento.setEmitente("FORNECEDOR:" + compra.getFornecedor().getFornecedorId());
        lancamento.setValor(compra.getTotal());
        lancamento.setCompraEstoque(true);
        if (lancamentoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        l ->
                                l.getReferencia().equals(lancamento.getReferencia())
                                        && l.getEmitente().equals(lancamento.getEmitente())
                                        && l.getTipo().equals("DESPESA")))
            throw erro(
                    "Obrigação desta compra já contabilizada; concilie a origem antes de registrar"
                        + " o recebimento.");
        lancamentoRepository.save(lancamento);
        auditoriaService.registrar("INCLUSAO", "Lancamento", lancamento.getLancamentoId());
    }

    public Lancamento origemMaquina(
            Lancamento existente,
            String referencia,
            String categoria,
            BigDecimal valor,
            LocalDate data,
            Safra safra,
            Lote lote,
            Tarefa tarefa) {
        Lancamento lancamento = existente;
        if (lancamento == null) {
            lancamento =
                    lancamentoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                            .filter(
                                    l ->
                                            l.getTipo().equals("DESPESA")
                                                    && l.getReferencia().equals(referencia)
                                                    && l.getEmitente().equals("MAQUINA"))
                            .findFirst()
                            .orElse(null);
        }
        if (lancamento != null) {
            final Long origemId = lancamento.getLancamentoId();
            boolean vinculado =
                    abastecimentoRepository
                            .findByFazenda_FazendaId(contexto.codFazenda())
                            .stream()
                            .anyMatch(
                                    a ->
                                            a.getLancamento() != null
                                                    && a.getLancamento()
                                                            .getLancamentoId()
                                                            .equals(origemId));
            vinculado |=
                    manutencaoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                            .anyMatch(
                                    m ->
                                            m.getLancamento() != null
                                                    && m.getLancamento()
                                                            .getLancamentoId()
                                                            .equals(origemId));
            if (vinculado) throw erro("Origem financeira já vinculada a uma operação de máquina.");
            if (!lancamento.getTipo().equals("DESPESA")
                    || lancamento.isCompraEstoque()
                    || lancamento.getValor().compareTo(valor) != 0
                    || !Objects.equals(lancamento.getReferencia(), referencia)
                    || !Objects.equals(
                            lancamento.getSafra() == null
                                    ? null
                                    : lancamento.getSafra().getSafraId(),
                            safra == null ? null : safra.getSafraId())
                    || !Objects.equals(
                            lancamento.getLote() == null ? null : lancamento.getLote().getLoteId(),
                            lote == null ? null : lote.getLoteId())
                    || !Objects.equals(
                            lancamento.getTarefa() == null
                                    ? null
                                    : lancamento.getTarefa().getTarefaId(),
                            tarefa == null ? null : tarefa.getTarefaId()))
                throw erro("Origem financeira incompatível com o valor ou destino.");
            return lancamento;
        }
        lancamento = new Lancamento();
        lancamento.setFazenda(contexto.fazenda());
        lancamento.setTipo("DESPESA");
        lancamento.setReferencia(referencia);
        lancamento.setEmitente("MAQUINA");
        lancamento.setCategoria(categoria);
        lancamento.setDescricao(categoria);
        lancamento.setDtaOperacao(data);
        lancamento.setValor(valor);
        lancamento.setSafra(safra);
        lancamento.setLote(lote);
        lancamento.setTarefa(tarefa);
        lancamento = lancamentoRepository.save(lancamento);
        auditoriaService.registrar("INCLUSAO", "Lancamento", lancamento.getLancamentoId());
        return lancamento;
    }
}

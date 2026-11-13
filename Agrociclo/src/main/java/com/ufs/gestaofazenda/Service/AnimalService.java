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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnimalService {
    private final AnimalRepository animalRepository;
    private final AplicacaoRepository aplicacaoRepository;
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final LoteRepository loteRepository;
    private final PesagemRepository pesagemRepository;
    private final ProducaoPecuariaRepository producaoPecuariaRepository;
    private final VinculoAnimalLoteRepository vinculoAnimalLoteRepository;

    private Animal buscarEntidade(Long id) {
        Animal entidade =
                animalRepository
                        .findByAnimalIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Animal não encontrado nesta fazenda."));

        return entidade;
    }

    private AnimalDTO.Response toResponse(Animal entidade) {
        return new AnimalDTO.Response(
                entidade.getAnimalId(),
                entidade.getFazenda().getFazendaId(),
                entidade.isAtivo() ? entidade.getLoteAtual().getLoteId() : null,
                entidade.getIdentificacao(),
                entidade.getEspecie(),
                entidade.getRaca(),
                entidade.getPeso(),
                idadeNaEntrada(entidade.getDtaNascimento(), entidade.getDtaEntrada(), entidade.getIdadeMeses()),
                entidade.getDtaNascimento(),
                entidade.getDtaEntrada(),
                entidade.getObservacoes(),
                entidade.getDtaBaixa(),
                entidade.getMotivoBaixa(),
                entidade.isAtivo());
    }

    private void aplicarRequest(Animal entidade, AnimalDTO.Request request) {
        entidade.setLoteAtual(
                request.codLoteAtual() == null
                        ? null
                        : loteRepository
                                .findById(request.codLoteAtual())
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(() -> erro("Lote inexistente ou de outra fazenda.")));
        entidade.setIdentificacao(request.identificacao().trim());
        entidade.setEspecie(request.especie().trim());
        entidade.setRaca(request.raca().trim());
        entidade.setPeso(request.peso());
        entidade.setDtaNascimento(request.dtaNascimento());
        entidade.setDtaEntrada(request.dtaEntrada());
        entidade.setObservacoes(request.observacoes());
        if (!entidade.getLoteAtual().isAtivo()
                || entidade.getDtaEntrada().isBefore(entidade.getLoteAtual().getDtaFormacao()))
            throw erro("Data de entrada anterior à formação do lote ou lote inativo.");
        if (entidade.getDtaNascimento() != null
                && entidade.getDtaNascimento().isAfter(entidade.getDtaEntrada()))
            throw erro("Nascimento posterior à entrada.");
        entidade.setIdadeMeses(idadeNaEntrada(request.dtaNascimento(), request.dtaEntrada(),
                request.idadeMeses()));
    }

    private static Integer idadeNaEntrada(LocalDate nascimento, LocalDate entrada, Integer idadeInformada) {
        if (nascimento == null || nascimento.isAfter(entrada)) return idadeInformada;
        return Math.toIntExact(ChronoUnit.MONTHS.between(nascimento, entrada));
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public AnimalDTO.Response cadastrar(AnimalDTO.Request request) {
        contexto.bloquearFazenda();
        if (animalRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        e ->
                                e.getIdentificacao()
                                        .equalsIgnoreCase(request.identificacao().trim())))
            throw erro("Animal já cadastrado.");
        Animal entidade = new Animal();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = animalRepository.saveAndFlush(entidade);
        VinculoAnimalLote vinculo = new VinculoAnimalLote();
        vinculo.setFazenda(entidade.getFazenda());
        vinculo.setAnimal(entidade);
        vinculo.setLote(entidade.getLoteAtual());
        vinculo.setDtaInicio(entidade.getDtaEntrada());
        vinculoAnimalLoteRepository.saveAndFlush(vinculo);
        Pesagem inicial = new Pesagem();
        inicial.setFazenda(entidade.getFazenda());
        inicial.setAnimal(entidade);
        inicial.setLote(entidade.getLoteAtual());
        inicial.setDtaPesagem(entidade.getDtaEntrada());
        inicial.setPeso(entidade.getPeso());
        inicial.setComposicao(entidade.getAnimalId().toString());
        inicial.setObservacao("Pesagem inicial do cadastro.");
        pesagemRepository.save(inicial);
        auditoriaService.registrar("INCLUSAO", "Animal", entidade.getAnimalId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<AnimalDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return animalRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public AnimalDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void baixar(Long id, AnimalDTO.BaixaRequest request) {
        contexto.bloquearFazenda();
        Animal animal = buscarEntidade(id);
        if (!animal.isAtivo()) return;
        LocalDate hoje = LocalDate.now();
        VinculoAnimalLote vinculo = vinculoAnimalLoteRepository.findByAnimal_AnimalIdAndDtaFimIsNull(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "Animal sem vínculo aberto para registrar a baixa."));
        if (hoje.isBefore(vinculo.getDtaInicio()) || hoje.isBefore(animal.getDtaEntrada())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Data incompatível com o histórico do animal.");
        }
        vinculo.setDtaFim(hoje);
        animal.setAtivo(false);
        animal.setDtaBaixa(hoje);
        animal.setMotivoBaixa(request.motivo());
        auditoriaService.registrar("BAIXA", "Animal", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void reativar(Long id) {
        contexto.bloquearFazenda();
        Animal animal = buscarEntidade(id);
        if (animal.isAtivo()) return;

        Lote lote = animal.getLoteAtual();
        if (lote == null || !lote.isAtivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Reative o último lote do animal antes de reativar o animal.");
        }
        var ultimo = vinculoAnimalLoteRepository.findFirstByAnimal_AnimalIdOrderByDtaInicioDesc(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "O animal não possui histórico de vínculo com um lote."));
        LocalDate hoje = LocalDate.now();
        if (!ultimo.getLote().getLoteId().equals(lote.getLoteId()) || hoje.isBefore(ultimo.getDtaInicio())
                || (ultimo.getDtaFim() != null && hoje.isBefore(ultimo.getDtaFim()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Histórico incompatível com a reativação do animal.");
        }
        if (hoje.equals(ultimo.getDtaFim())) {
            // Os vínculos usam precisão de dia e não podem se sobrepor.
            ultimo.setDtaFim(null);
        } else if (ultimo.getDtaFim() != null) {
            var novo = new VinculoAnimalLote();
            novo.setAnimal(animal);
            novo.setFazenda(animal.getFazenda());
            novo.setLote(lote);
            novo.setDtaInicio(hoje);
            vinculoAnimalLoteRepository.save(novo);
        }
        animal.setAtivo(true);
        animal.setDtaBaixa(null);
        animal.setMotivoBaixa(null);
        auditoriaService.registrar("REATIVACAO", "Animal", id);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public AnimalDTO.Response transferir(
            Long id, TransferenciaDTO.Request request) {
        contexto.bloquearFazenda();
        Animal animal = buscarEntidade(id);
        if (!animal.isAtivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Animal baixado não pode ser transferido.");
        }
        Lote destino =
                loteRepository
                        .findByLoteIdAndFazenda_FazendaId(
                                request.codLoteDestino(), contexto.codFazenda())
                        .orElseThrow(() -> erro("Lote de destino inválido."));
        var atual =
                vinculoAnimalLoteRepository
                        .findByFazenda_FazendaId(contexto.codFazenda())
                        .stream()
                        .filter(
                                v ->
                                        v.getAnimal().getAnimalId().equals(id)
                                                && v.getDtaFim() == null)
                        .findFirst()
                        .orElseThrow();
        LocalDate data = request.dtaOperacao();
        if (destino.getLoteId().equals(atual.getLote().getLoteId())
                || !destino.isAtivo()
                || !data.isAfter(atual.getDtaInicio())
                || data.isBefore(destino.getDtaFormacao())
                || data.isAfter(LocalDate.now()))
            throw erro("Destino ou data incompatível com o histórico do animal.");
        boolean posterior =
                pesagemRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                        .anyMatch(
                                p ->
                                        p.getLote() != null
                                                && p.getLote()
                                                        .getLoteId()
                                                        .equals(atual.getLote().getLoteId())
                                                && !p.getDtaPesagem().isBefore(data));
        posterior |=
                aplicacaoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                        .anyMatch(
                                a ->
                                        a.getLote() != null
                                                && a.getLote()
                                                        .getLoteId()
                                                        .equals(atual.getLote().getLoteId())
                                                && !a.getDtaOperacao().isBefore(data));
        posterior |=
                producaoPecuariaRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                        .anyMatch(
                                p ->
                                        p.getLote() != null
                                                && p.getLote()
                                                        .getLoteId()
                                                        .equals(atual.getLote().getLoteId())
                                                && !p.getDtaOperacao().isBefore(data));
        if (posterior)
            throw erro(
                    "Transferência retroativa alteraria a composição de operações já registradas.");
        atual.setDtaFim(data.minusDays(1));
        vinculoAnimalLoteRepository.saveAndFlush(atual);
        VinculoAnimalLote novo = new VinculoAnimalLote();
        novo.setFazenda(animal.getFazenda());
        novo.setAnimal(animal);
        novo.setLote(destino);
        novo.setDtaInicio(data);
        vinculoAnimalLoteRepository.save(novo);
        animal.setLoteAtual(destino);
        auditoriaService.registrar("TRANSFERENCIA", "Animal", id);
        return toResponse(animal);
    }
}

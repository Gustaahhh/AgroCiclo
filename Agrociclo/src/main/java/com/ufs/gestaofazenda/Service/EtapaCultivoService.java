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
public class EtapaCultivoService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final EtapaCultivoRepository etapaCultivoRepository;
    private final ProducaoColheitaRepository producaoColheitaRepository;
    private final SafraRepository safraRepository;
    private final SafraService safraService;

    private EtapaCultivo buscarEntidade(Long id) {
        EtapaCultivo entidade =
                etapaCultivoRepository
                        .findByEtapaCultivoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "EtapaCultivo não encontrado nesta fazenda."));

        return entidade;
    }

    private EtapaCultivoDTO.Response toResponse(EtapaCultivo entidade) {
        return new EtapaCultivoDTO.Response(
                entidade.getEtapaCultivoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getSafra() == null ? null : entidade.getSafra().getSafraId(),
                entidade.getEtapa(),
                entidade.getDtaOperacao(),
                entidade.getObservacoes());
    }

    private void aplicarRequest(
            EtapaCultivo entidade, EtapaCultivoDTO.Request request) {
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
        entidade.setEtapa(request.etapa().trim());
        entidade.setDtaOperacao(request.dtaOperacao());
        entidade.setObservacoes(request.observacoes());
        if (entidade.getSafra() == null) {
            if (request.novaSafra() == null || !"PREPARO".equals(entidade.getEtapa()))
                throw erro("Novo ciclo exige os dados da safra e primeiro preparo.");
            SafraDTO.Request novaSafra = request.novaSafra();
                SafraDTO.Request safraComData =
                        new SafraDTO.Request(
                                novaSafra.codTalhao(),
                                novaSafra.identificacao(),
                                novaSafra.cultura(),
                                novaSafra.variedade(),
                                entidade.getDtaOperacao(),
                                novaSafra.dtaFimPrevista(),
                                novaSafra.areaPlantadaHa(),
                                novaSafra.observacoes());
                Long id = safraService.cadastrar(safraComData).safraId();
            entidade.setSafra(safraRepository.findById(id).orElseThrow());
        } else if (request.novaSafra() != null)
            throw erro("Informe safra existente ou novo ciclo, não ambos.");
        Safra safra = safraRepository.bloquear(entidade.getSafra().getSafraId()).orElseThrow();
        var historico =
                etapaCultivoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                        .filter(e -> e.getSafra().getSafraId().equals(safra.getSafraId()))
                        .sorted(
                                Comparator.comparing(EtapaCultivo::getDtaOperacao)
                                        .thenComparing(EtapaCultivo::getEtapaCultivoId))
                        .toList();
        String ultima =
                historico.isEmpty() ? "PLANEJADA" : historico.get(historico.size() - 1).getEtapa();
        String esperada =
                switch (ultima) {
                    case "PLANEJADA" -> "PREPARO";
                    case "PREPARO" -> "PLANTIO";
                    case "PLANTIO" -> "COLHEITA";
                    case "COLHEITA" -> "ENCERRAMENTO";
                    default -> "";
                };
        if (!entidade.getEtapa().equals(esperada))
            throw erro("Etapa fora de sequência ou ciclo encerrado.");
        if (!historico.isEmpty()
                && entidade.getDtaOperacao()
                        .isBefore(historico.get(historico.size() - 1).getDtaOperacao()))
            throw erro("Datas das etapas devem ser não decrescentes.");
        if (entidade.getEtapa().equals("ENCERRAMENTO")) {
            var producoes =
                    producaoColheitaRepository
                            .findByFazenda_FazendaId(contexto.codFazenda())
                            .stream()
                            .filter(p -> p.getSafra().getSafraId().equals(safra.getSafraId()))
                            .toList();
            if (producoes.isEmpty()
                    || producoes.stream()
                            .anyMatch(p -> p.getDtaOperacao().isAfter(entidade.getDtaOperacao())))
                throw erro(
                        "Encerramento exige produção ou perda documentada e data posterior aos"
                            + " registros.");
        }
        safra.setStatus(
                entidade.getEtapa().equals("ENCERRAMENTO") ? "ENCERRADA" : entidade.getEtapa());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public EtapaCultivoDTO.Response cadastrar(
            EtapaCultivoDTO.Request request) {
        contexto.bloquearFazenda();

        EtapaCultivo entidade = new EtapaCultivo();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = etapaCultivoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "EtapaCultivo", entidade.getEtapaCultivoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<EtapaCultivoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return etapaCultivoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public EtapaCultivoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

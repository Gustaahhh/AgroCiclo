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
public class VersaoLimitesService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final TalhaoRepository talhaoRepository;
    private final VersaoLimitesRepository versaoLimitesRepository;

    private VersaoLimites buscarEntidade(Long id) {
        VersaoLimites entidade =
                versaoLimitesRepository
                        .findByVersaoLimitesIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "VersaoLimites não encontrado nesta fazenda."));

        return entidade;
    }

    private VersaoLimitesDTO.Response toResponse(VersaoLimites entidade) {
        return new VersaoLimitesDTO.Response(
                entidade.getVersaoLimitesId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getTalhao() == null ? null : entidade.getTalhao().getTalhaoId(),
                entidade.getDescricaoLimites(),
                entidade.getDtaRegistro());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<VersaoLimitesDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return versaoLimitesRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public VersaoLimitesDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }
}

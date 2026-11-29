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
public class MaquinaService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final MaquinaRepository maquinaRepository;

    private Maquina buscarEntidade(Long id) {
        Maquina entidade =
                maquinaRepository
                        .findByMaquinaIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Maquina não encontrado nesta fazenda."));

        return entidade;
    }

    private MaquinaDTO.Response toResponse(Maquina entidade) {
        return new MaquinaDTO.Response(
                entidade.getMaquinaId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getIdentificacao(),
                entidade.getModelo(),
                entidade.getAno(),
                entidade.getChassi(),
                entidade.isAbastecivel(),
                entidade.getUnidadeMedidor(),
                entidade.getLeitura(),
                entidade.getDtaLeitura(),
                entidade.isAtivo());
    }

    private void aplicarRequest(Maquina entidade, MaquinaDTO.Request request) {
        String anteriorUnidade = entidade.getUnidadeMedidor();
        BigDecimal anteriorLeitura = entidade.getLeitura();
        entidade.setIdentificacao(request.identificacao().trim());
        entidade.setModelo(request.modelo().trim());
        entidade.setAno(request.ano());
        entidade.setChassi(request.chassi());
        entidade.setAbastecivel(request.abastecivel());
        entidade.setUnidadeMedidor(request.unidadeMedidor());
        entidade.setLeitura(request.leitura());
        entidade.setDtaLeitura(request.dtaLeitura());
        if (entidade.getUnidadeMedidor() != null && entidade.getLeitura() == null)
            throw erro("Informe a leitura inicial do medidor.");
        if (entidade.getAno() > LocalDate.now().getYear() + 1) throw erro("Ano inválido.");
        if (entidade.getChassi() != null
                && !entidade.getChassi().isBlank()
                && maquinaRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                        .anyMatch(
                                m ->
                                        entidade.getChassi().equalsIgnoreCase(m.getChassi())
                                                && !Objects.equals(
                                                        m.getMaquinaId(), entidade.getMaquinaId())))
            throw erro("Chassi já cadastrado.");
        if (entidade.getMaquinaId() != null
                && (!Objects.equals(anteriorUnidade, entidade.getUnidadeMedidor())
                        || !Objects.equals(anteriorLeitura, entidade.getLeitura())))
            throw erro("Medidor e leitura devem ser preservados; registre o uso.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public MaquinaDTO.Response cadastrar(MaquinaDTO.Request request) {
        contexto.bloquearFazenda();
        if (maquinaRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(
                        e ->
                                e.getIdentificacao()
                                        .equalsIgnoreCase(request.identificacao().trim())))
            throw erro("Maquina já cadastrado.");
        Maquina entidade = new Maquina();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = maquinaRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Maquina", entidade.getMaquinaId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<MaquinaDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return maquinaRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public MaquinaDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public MaquinaDTO.Response atualizar(Long id, MaquinaDTO.Request request) {
        contexto.bloquearFazenda();
        Maquina entidade = buscarEntidade(id);
        aplicarRequest(entidade, request);
        entidade = maquinaRepository.saveAndFlush(entidade);
        auditoriaService.registrar("ALTERACAO", "Maquina", id);
        return toResponse(entidade);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void alterarSituacao(Long id, boolean ativo) {
        contexto.bloquearFazenda();
        Maquina entidade = buscarEntidade(id);
        if (entidade.isAtivo() == ativo) return;
        entidade.setAtivo(ativo);
        auditoriaService.registrar(ativo ? "REATIVACAO" : "DESATIVACAO", "Maquina", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void excluir(Long id) {
        contexto.bloquearFazenda();
        Maquina entidade = buscarEntidade(id);
        maquinaRepository.delete(entidade);
        maquinaRepository.flush();
        auditoriaService.registrar("EXCLUSAO", "Maquina", id);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<Map<String, Object>> opcoes(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500) throw erro("Paginação inválida.");
        return maquinaRepository.findByFazenda_FazendaId(contexto.codFazenda(),
                PageRequest.of(pagina, tamanho, org.springframework.data.domain.Sort.by("maquinaId")))
                .stream().map(e -> Map.<String,Object>of("maquinaId", e.getMaquinaId(),
                        "identificacao", e.getIdentificacao(), "unidadeMedidor", e.getUnidadeMedidor() == null ? "" : e.getUnidadeMedidor(),
                        "ativo", e.isAtivo())).toList();
    }
}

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
public class CargoService {
    private final AuditoriaService auditoriaService;
    private final CargoRepository cargoRepository;
    private final ContextoUsuario contexto;
    private final FuncionarioRepository funcionarioRepository;

    private Cargo buscarEntidade(Long id) {
        Cargo entidade =
                cargoRepository
                        .findByCargoIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Cargo não encontrado nesta fazenda."));

        return entidade;
    }

    private CargoDTO.Response toResponse(Cargo entidade) {
        return new CargoDTO.Response(
                entidade.getCargoId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getNome(),
                entidade.getAtribuicoes(),
                contexto.proprietario() ? entidade.getCustoHoraReferencia() : null,
                entidade.isAtivo());
    }

    private void aplicarRequest(Cargo entidade, CargoDTO.Request request) {
        entidade.setNome(request.nome().trim());
        entidade.setAtribuicoes(request.atribuicoes().trim());
        entidade.setCustoHoraReferencia(request.custoHoraReferencia());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public CargoDTO.Response cadastrar(CargoDTO.Request request) {
        contexto.bloquearFazenda();
        if (cargoRepository.findByFazenda_FazendaId(contexto.codFazenda()).stream()
                .anyMatch(e -> e.getNome().equalsIgnoreCase(request.nome().trim())))
            throw erro("Cargo já cadastrado.");
        Cargo entidade = new Cargo();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = cargoRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Cargo", entidade.getCargoId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public List<CargoDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return cargoRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public CargoDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public CargoDTO.Response atualizar(Long id, CargoDTO.Request request) {
        contexto.bloquearFazenda();
        Cargo entidade = buscarEntidade(id);
        aplicarRequest(entidade, request);
        entidade = cargoRepository.saveAndFlush(entidade);
        auditoriaService.registrar("ALTERACAO", "Cargo", id);
        return toResponse(entidade);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void alterarSituacao(Long id, boolean ativo) {
        contexto.bloquearFazenda();
        Cargo entidade = buscarEntidade(id);
        if (entidade.isAtivo() == ativo) return;
        if (!ativo && funcionarioRepository.existsByCargo_CargoIdAndAtivoTrue(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O cargo ainda está vinculado a funcionários ativos.");
        }
        entidade.setAtivo(ativo);
        auditoriaService.registrar(ativo ? "REATIVACAO" : "DESATIVACAO", "Cargo", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void excluir(Long id) {
        contexto.bloquearFazenda();
        Cargo entidade = buscarEntidade(id);
        cargoRepository.delete(entidade);
        cargoRepository.flush();
        auditoriaService.registrar("EXCLUSAO", "Cargo", id);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<Map<String, Object>> opcoes(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500) throw erro("Paginação inválida.");
        return cargoRepository.findByFazenda_FazendaId(contexto.codFazenda(),
                PageRequest.of(pagina, tamanho, org.springframework.data.domain.Sort.by("cargoId")))
                .stream().map(c -> Map.<String,Object>of("cargoId", c.getCargoId(),
                        "nome", c.getNome(), "atribuicoes", c.getAtribuicoes(), "ativo", c.isAtivo())).toList();
    }
}

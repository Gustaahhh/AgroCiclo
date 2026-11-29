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
public class FuncionarioService {
    private final AuditoriaService auditoriaService;
    private final CargoRepository cargoRepository;
    private final ContextoUsuario contexto;
    private final UsuarioRepository usuarioRepository;
    private final FuncionarioRepository funcionarioRepository;

    private Funcionario buscarEntidade(Long id) {
        Funcionario entidade =
                funcionarioRepository
                        .findByFuncionarioIdAndFazenda_FazendaId(id, contexto.codFazenda())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Funcionario não encontrado nesta fazenda."));

        return entidade;
    }

    private FuncionarioDTO.Response toResponse(Funcionario entidade) {
        return new FuncionarioDTO.Response(
                entidade.getFuncionarioId(),
                entidade.getFazenda().getFazendaId(),
                entidade.getCargo() == null ? null : entidade.getCargo().getCargoId(),
                entidade.getNome(),
                entidade.getEquipe(),
                entidade.getHorarioTrabalho(),
                contexto.proprietario() ? entidade.getCustoHoraIndividual() : null,
                contexto.proprietario() ? entidade.getCustoHoraEfetivo() : null,
                entidade.isAtivo());
    }

    private void aplicarRequest(
            Funcionario entidade, FuncionarioDTO.Request request) {
        entidade.setCargo(
                request.codCargo() == null
                        ? null
                        : cargoRepository
                                .findById(request.codCargo())
                                .filter(Cargo::isAtivo)
                                .filter(
                                        e ->
                                                e.getFazenda()
                                                        .getFazendaId()
                                                        .equals(contexto.codFazenda()))
                                .orElseThrow(() -> erro("Cargo inexistente ou de outra fazenda.")));
        entidade.setNome(request.nome().trim());
        entidade.setEquipe(request.equipe());
        entidade.setHorarioTrabalho(request.horarioTrabalho().trim());
        if (!contexto.proprietario() && request.custoHoraIndividual()!=null) throw erro("Somente o Proprietário pode definir custo-hora individual.");
        if(contexto.proprietario()) entidade.setCustoHoraIndividual(request.custoHoraIndividual());
        entidade.setCustoHoraEfetivo(
                entidade.getCustoHoraIndividual() != null
                        ? entidade.getCustoHoraIndividual()
                        : entidade.getCargo().getCustoHoraReferencia());
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public FuncionarioDTO.Response cadastrar(FuncionarioDTO.Request request) {
        contexto.bloquearFazenda();

        Funcionario entidade = new Funcionario();
        entidade.setFazenda(contexto.fazenda());
        aplicarRequest(entidade, request);
        entidade = funcionarioRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Funcionario", entidade.getFuncionarioId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public List<FuncionarioDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return funcionarioRepository
                .findByFazenda_FazendaId(contexto.codFazenda(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public FuncionarioDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
    public FuncionarioDTO.Response atualizar(
            Long id, FuncionarioDTO.Request request) {
        contexto.bloquearFazenda();
        Funcionario entidade = buscarEntidade(id);
        aplicarRequest(entidade, request);
        entidade = funcionarioRepository.saveAndFlush(entidade);
        auditoriaService.registrar("ALTERACAO", "Funcionario", id);
        return toResponse(entidade);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void alterarSituacao(Long id, boolean ativo) {
        contexto.bloquearFazenda();
        Funcionario entidade = buscarEntidade(id);
        if (entidade.isAtivo() == ativo) return;
        if (!ativo && usuarioRepository.existsByFuncionario_FuncionarioIdAndAtivoTrue(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Desative a conta de acesso vinculada antes de desativar o funcionário.");
        }
        if (ativo && !entidade.getCargo().isAtivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Reative o cargo antes de reativar o funcionário.");
        }
        entidade.setAtivo(ativo);
        auditoriaService.registrar(ativo ? "REATIVACAO" : "DESATIVACAO", "Funcionario", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void excluir(Long id) {
        contexto.bloquearFazenda();
        Funcionario entidade = buscarEntidade(id);
        funcionarioRepository.delete(entidade);
        funcionarioRepository.flush();
        auditoriaService.registrar("EXCLUSAO", "Funcionario", id);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO','OPERADOR')")
    public List<Map<String, Object>> opcoes(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500) throw erro("Paginação inválida.");
        return funcionarioRepository.findByFazenda_FazendaId(contexto.codFazenda(),
                PageRequest.of(pagina, tamanho, org.springframework.data.domain.Sort.by("funcionarioId")))
                .stream().map(e -> Map.<String,Object>of("funcionarioId", e.getFuncionarioId(),
                        "nome", e.getNome(), "ativo", e.isAtivo())).toList();
    }
}

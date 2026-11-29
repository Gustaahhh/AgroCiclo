package com.ufs.gestaofazenda.Service;

import com.ufs.gestaofazenda.Config.ContextoUsuario;
import com.ufs.gestaofazenda.DTO.*;
import com.ufs.gestaofazenda.Entity.*;
import com.ufs.gestaofazenda.Repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final AuditoriaService auditoriaService;
    private final ContextoUsuario contexto;
    private final FuncionarioRepository funcionarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioRepository usuarioRepository;

    private Usuario buscarEntidade(Long id) {
        Usuario entidade =
                usuarioRepository
                        .findById(id)
                        .filter(
                                u ->
                                        u.getFazendas().stream()
                                                .anyMatch(
                                                        f ->
                                                                f.getFazendaId()
                                                                        .equals(
                                                                                contexto
                                                                                        .codFazenda())))
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Usuario não encontrado nesta fazenda."));

        return entidade;
    }

    private UsuarioDTO.Response toResponse(Usuario entidade) {
        return new UsuarioDTO.Response(
                entidade.getEmail(),
                entidade.getUsuarioId(),
                entidade.getFuncionario() == null ? null : entidade.getFuncionario().getFuncionarioId(),
                entidade.getLogin(),
                entidade.getPerfil(),
                entidade.isAtivo(),
                entidade.getDtaCadastro(),
                entidade.getFazendas().stream().map(Fazenda::getFazendaId).collect(Collectors.toSet()));
    }

    private void aplicarRequest(Usuario entidade, UsuarioDTO.Request request) {
        if (request.perfil() != Perfil.GERENTE_CAMPO && request.perfil() != Perfil.OPERADOR) {
            throw erro("Contas de funcionários devem ter perfil Gerente de Campo ou Operador.");
        }
        if (request.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw erro("Use uma senha de até 72 bytes.");
        }
        entidade.setFuncionario(
                request.codFuncionario() == null
                        ? null
                        : funcionarioRepository
                                .findById(request.codFuncionario())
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
        if (!entidade.getFuncionario().isAtivo()) throw erro("Funcionário inativo.");
        entidade.setLogin(request.login().trim().toLowerCase(Locale.ROOT));
        entidade.setEmail(request.email() == null ? entidade.getLogin() : request.email().trim());
        entidade.setPerfil(request.perfil());
        if (usuarioRepository.existsByFuncionario_FuncionarioId(
                entidade.getFuncionario().getFuncionarioId()))
            throw erro("Funcionário já possui conta.");
        if (usuarioRepository.findByLoginIgnoreCase(entidade.getLogin()).isPresent())
            throw erro("Login já utilizado.");
        entidade.setSenhaHash(passwordEncoder.encode(request.senha()));
        if (request.codFazendas() == null || request.codFazendas().isEmpty())
            throw erro("Informe as fazendas da conta.");
        for (Long codFazenda : request.codFazendas()) {
            Fazenda fazenda =
                    contexto.usuario().getFazendas().stream()
                            .filter(Fazenda::isAtiva)
                            .filter(f -> f.getFazendaId().equals(codFazenda))
                            .findFirst()
                            .orElseThrow(
                                    () ->
                                            erro(
                                                    "Não é permitido conceder acesso a fazenda não"
                                                        + " administrada."));
            entidade.getFazendas().add(fazenda);
        }
        if (entidade.getFazendas().stream()
                .noneMatch(
                        f ->
                                f.getFazendaId()
                                        .equals(
                                                entidade.getFuncionario()
                                                        .getFazenda()
                                                        .getFazendaId())))
            throw erro("A fazenda do funcionário deve integrar seus vínculos.");
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public UsuarioDTO.Response cadastrar(UsuarioDTO.Request request) {
        contexto.bloquearFazenda();

        Usuario entidade = new Usuario();

        aplicarRequest(entidade, request);
        entidade = usuarioRepository.saveAndFlush(entidade);

        auditoriaService.registrar("INCLUSAO", "Usuario", entidade.getUsuarioId());
        return toResponse(entidade);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public List<UsuarioDTO.Response> listar(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > 500)
            throw erro("Paginação inválida; use tamanho entre 1 e 500.");
        return usuarioRepository.findDistinctByFazendas_FazendaId(contexto.codFazenda()).stream()
                .sorted(Comparator.comparing(Usuario::getUsuarioId))
                .skip((long) pagina * tamanho)
                .limit(tamanho)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public UsuarioDTO.Response buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void desativar(Long id) {
        // Serialize account changes globally as a user may belong to multiple farms.
        contexto.bloquearFazenda();
        Usuario usuario = buscarEntidade(id);
        if (!usuario.isAtivo()) return;
        if (usuario.getPerfil() == Perfil.PROPRIETARIO) {
            for (Fazenda fazenda : usuario.getFazendas()) {
                long ativos =
                        usuarioRepository
                                .findDistinctByFazendas_FazendaId(fazenda.getFazendaId())
                                .stream()
                                .filter(u -> u.isAtivo() && u.getPerfil() == Perfil.PROPRIETARIO)
                                .count();
                if (ativos <= 1)
                    throw erro(
                            "Não é permitido desativar o último Proprietário ativo de uma"
                                + " fazenda.");
            }
        }
        usuario.setAtivo(false);
        usuario.setVersaoCredenciais(usuario.getVersaoCredenciais() + 1);
        auditoriaService.registrar("DESATIVACAO", "Usuario", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public void reativar(Long id) {
        contexto.bloquearFazenda();
        Usuario usuario = buscarEntidade(id);
        if (usuario.isAtivo()) return;
        var fazendasAdministradas = contexto.usuario().getFazendas().stream()
                .map(Fazenda::getFazendaId).collect(Collectors.toSet());
        if (usuario.getFazendas().stream().map(Fazenda::getFazendaId)
                .anyMatch(fazenda -> !fazendasAdministradas.contains(fazenda))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Somente quem administra todas as fazendas vinculadas pode reativar esta conta.");
        }
        var funcionario = usuario.getFuncionario();
        if (usuario.getPerfil() != Perfil.PROPRIETARIO
                && (funcionario == null || !funcionario.isAtivo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Esta conta precisa de um funcionário ativo para ser reativada.");
        }
        usuario.setAtivo(true);
        usuario.setVersaoCredenciais(usuario.getVersaoCredenciais() + 1);
        auditoriaService.registrar("REATIVACAO", "Usuario", id);
    }

    @Transactional
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public UsuarioDTO.Response atualizarEmail(Long id, UsuarioDTO.EmailRequest request) {
        contexto.bloquearFazenda();
        Usuario usuario = buscarEntidade(id);
        usuario.setEmail(request.email());
        auditoriaService.registrar("ALTERACAO", "Usuario", id);
        return toResponse(usuario);
    }
}

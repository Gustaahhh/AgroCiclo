package com.ufs.gestaofazenda.Config;

import com.ufs.gestaofazenda.Entity.*;
import com.ufs.gestaofazenda.Repository.*;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;

@Component
@RequiredArgsConstructor
public class ContextoUsuario {
    private final UsuarioRepository usuarioRepository;
    private final FazendaRepository fazendaRepository;
    private final HttpServletRequest request;

    // Contexto explícito e limitado à thread do trabalhador; nunca vem de parâmetro HTTP.
    private final ThreadLocal<Long> fazendaTrabalho = new ThreadLocal<>();

    public <T> T executarTrabalho(Long codFazenda, java.util.function.Supplier<T> operacao) {
        try { fazendaTrabalho.set(codFazenda); return operacao.get(); }
        finally { fazendaTrabalho.remove(); }
    }

    public static boolean primeiraFazendaPendente(Usuario usuario) {
        return usuario.getPerfil() == Perfil.PROPRIETARIO && usuario.getFazendas().isEmpty();
    }

    public static boolean podeAutenticar(Usuario usuario) {
        if (!usuario.isAtivo()) return false;
        if (usuario.getPerfil() == Perfil.PROPRIETARIO) return true;
        Funcionario funcionario = usuario.getFuncionario();
        return funcionario != null && funcionario.isAtivo()
                && usuario.getFazendas().stream().anyMatch(Fazenda::isAtiva);
    }

    public Usuario usuario() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida.");
        return usuarioRepository
                .findByLoginIgnoreCase(auth.getName())
                .filter(ContextoUsuario::podeAutenticar)
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Conta inativa ou sessão inválida."));
    }

    public Fazenda fazenda() {
        Usuario usuario = usuario();
        String valor = fazendaTrabalho.get() == null ? request.getHeader("X-Fazenda-Id") : fazendaTrabalho.get().toString();
        if (primeiraFazendaPendente(usuario))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cadastre sua primeira fazenda.");
        if (valor == null) {
            Funcionario funcionario = usuario.getFuncionario();
            if (funcionario != null) {
                Long principal = funcionario.getFazenda().getFazendaId();
                var fazendaPrincipal = usuario.getFazendas().stream()
                        .filter(Fazenda::isAtiva)
                        .filter(fazenda -> fazenda.getFazendaId().equals(principal))
                        .findFirst();
                if (fazendaPrincipal.isPresent()) return fazendaPrincipal.get();
            }
            return usuario.getFazendas().stream()
                    .filter(Fazenda::isAtiva)
                    .min(Comparator.comparing(Fazenda::getFazendaId))
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.FORBIDDEN, "Esta conta não possui fazenda ativa autorizada."));
        }
        Long codFazenda;
        try {
            codFazenda = Long.valueOf(valor);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "X-Fazenda-Id inválido.");
        }
        return usuario.getFazendas().stream()
                .filter(f -> f.getFazendaId().equals(codFazenda) && f.isAtiva())
                .findFirst()
                .orElseThrow(
                        () ->
                                new ResponseStatusException(
                                        HttpStatus.FORBIDDEN, "Fazenda não autorizada."));
    }

    public Long codFazenda() {
        return fazenda().getFazendaId();
    }

    public boolean proprietario() {
        return usuario().getPerfil() == Perfil.PROPRIETARIO;
    }

    public boolean operador() {
        return usuario().getPerfil() == Perfil.OPERADOR;
    }

    public void bloquearFazenda() {
        fazendaRepository.bloquearAtiva(codFazenda()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.FORBIDDEN, "Fazenda inativa ou não autorizada."));
    }
}

package com.ufs.gestaofazenda.Service;

import com.ufs.gestaofazenda.Config.ContextoUsuario;
import com.ufs.gestaofazenda.Config.UsuarioAutenticado;
import com.ufs.gestaofazenda.DTO.MeuPerfilDTO;
import com.ufs.gestaofazenda.Repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROPRIETARIO')")
public class MeuPerfilService {
    private final ContextoUsuario contexto;
    private final UsuarioRepository usuarios;
    private final AuditoriaService auditoria;
    private final PasswordEncoder encoder;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public MeuPerfilDTO.Response consultar() {
        var conta = contexto.usuario();
        return new MeuPerfilDTO.Response(conta.getLogin(), conta.getEmail());
    }

    @Transactional
    public MeuPerfilDTO.Resultado atualizar(MeuPerfilDTO.Alteracao alteracao) {
        // A mesma trava do autocadastro serializa a atribuição de e-mails de acesso.
        entityManager.createNativeQuery("select id from trava_setup where id = 1 for update")
                .getSingleResult();
        var conta = contexto.usuario();
        var autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (!UsuarioAutenticado.sessaoAtual(autenticacao.getPrincipal(), conta)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Entre novamente para alterar a conta.");
        }
        String login = normalizar(alteracao.novoLogin());
        String alertas = limparEmail(alteracao.emailAlertas());
        String novaSenha = alteracao.novaSenha();
        boolean alterarLogin = login != null && !login.equalsIgnoreCase(conta.getLogin());
        boolean alterarSenha = novaSenha != null && !novaSenha.isBlank();

        if (alterarLogin || alterarSenha) {
            String senhaAtual = alteracao.senhaAtual();
            if (senhaAtual == null || senhaAtual.isBlank() || tamanho(senhaAtual) > 72
                    || !encoder.matches(senhaAtual, conta.getSenhaHash())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe a senha atual correta.");
            }
            if (alterarLogin && usuarios.findByLoginIgnoreCase(login).isPresent()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Este e-mail de acesso já está em uso.");
            }
            if (alterarSenha && (novaSenha.length() < 10 || tamanho(novaSenha) > 72)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Use uma nova senha com pelo menos 10 caracteres e até 72 bytes.");
            }
        }

        if (alterarLogin || alterarSenha || !Objects.equals(alertas, conta.getEmail())) {
            auditoria.registrarPerfil(conta);
            conta.setEmail(alertas);
            if (alterarLogin) conta.setLogin(login);
            if (alterarSenha) conta.setSenhaHash(encoder.encode(novaSenha));
            if (alterarLogin || alterarSenha) {
                conta.setVersaoCredenciais(conta.getVersaoCredenciais() + 1);
            }
        }
        return new MeuPerfilDTO.Resultado(alterarLogin || alterarSenha);
    }

    private static String normalizar(String email) {
        String limpo = limparEmail(email);
        return limpo == null ? null : limpo.toLowerCase(Locale.ROOT);
    }

    private static String limparEmail(String email) {
        return email == null || email.isBlank() ? null : email.trim();
    }

    private static int tamanho(String senha) {
        return senha.getBytes(StandardCharsets.UTF_8).length;
    }
}

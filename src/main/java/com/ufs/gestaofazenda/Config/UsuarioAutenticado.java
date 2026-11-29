package com.ufs.gestaofazenda.Config;

import com.ufs.gestaofazenda.Entity.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

public final class UsuarioAutenticado extends User {
    private static final long serialVersionUID = 1L;

    private final Long usuarioId;
    private final long versaoCredenciais;

    public UsuarioAutenticado(Usuario usuario) {
        super(usuario.getLogin(), usuario.getSenhaHash(), autoridades(usuario));
        this.usuarioId = usuario.getUsuarioId();
        this.versaoCredenciais = usuario.getVersaoCredenciais();
    }

    private static List<GrantedAuthority> autoridades(Usuario usuario) {
        return List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name()));
    }

    public static boolean sessaoAtual(Object principal, Usuario usuario) {
        if (principal instanceof UsuarioAutenticado conta) {
            return conta.usuarioId.equals(usuario.getUsuarioId())
                    && conta.versaoCredenciais == usuario.getVersaoCredenciais();
        }
        return usuario.getVersaoCredenciais() == 0;
    }
}

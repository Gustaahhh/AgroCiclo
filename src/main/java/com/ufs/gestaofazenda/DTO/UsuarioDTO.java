package com.ufs.gestaofazenda.DTO;

import com.ufs.gestaofazenda.Entity.Perfil;

import jakarta.validation.constraints.*;

import java.time.*;
import java.util.*;

public class UsuarioDTO {
    public record Request(
            @Email String email,
            @NotNull Long codFuncionario,
            @NotBlank @Email @Size(max=254) String login,
            @NotNull Perfil perfil,
            @NotBlank @Size(min = 10, max = 72) String senha,
            @NotEmpty Set<@NotNull Long> codFazendas
    ) {}

    public record Response(
            String email,
            Long usuarioId,
            Long codFuncionario,
            String login,
            Perfil perfil,
            boolean ativo,
            Instant dtaCadastro,
            Set<Long> codFazendas
    ) {}

    public record EmailRequest(
            @NotBlank @Email String email
    ) {}
}

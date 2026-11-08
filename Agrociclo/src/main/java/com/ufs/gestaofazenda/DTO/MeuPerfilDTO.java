package com.ufs.gestaofazenda.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public final class MeuPerfilDTO {
    private MeuPerfilDTO() {}

    public record Response(String login, String emailAlertas) {}

    public record Alteracao(
            @Email @Size(max = 254) String novoLogin,
            @Email @Size(max = 254) String emailAlertas,
            @Size(max = 72) String senhaAtual,
            @Size(max = 72) String novaSenha) {}

    public record Resultado(boolean exigeNovoLogin) {}
}

package com.ufs.gestaofazenda.Controller;

import com.ufs.gestaofazenda.DTO.MeuPerfilDTO;
import com.ufs.gestaofazenda.Service.MeuPerfilService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/meu-perfil")
@RequiredArgsConstructor
public class MeuPerfilController {
    private final MeuPerfilService perfis;

    @GetMapping
    public MeuPerfilDTO.Response consultar() {
        return perfis.consultar();
    }

    @PutMapping
    public MeuPerfilDTO.Resultado atualizar(@Valid @RequestBody MeuPerfilDTO.Alteracao alteracao,
            HttpServletRequest request) {
        var resultado = perfis.atualizar(alteracao);
        if (resultado.exigeNovoLogin()) {
            var sessao = request.getSession(false);
            if (sessao != null) sessao.invalidate();
        }
        return resultado;
    }
}

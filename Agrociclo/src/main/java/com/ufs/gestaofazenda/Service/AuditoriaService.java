package com.ufs.gestaofazenda.Service;

import com.ufs.gestaofazenda.Config.ContextoUsuario;
import com.ufs.gestaofazenda.DTO.AuditoriaDTO;
import com.ufs.gestaofazenda.Entity.Auditoria;
import com.ufs.gestaofazenda.Entity.Fazenda;
import com.ufs.gestaofazenda.Entity.Usuario;
import com.ufs.gestaofazenda.Repository.AuditoriaRepository;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditoriaService {
    private final AuditoriaRepository auditoriaRepository;
    private final ContextoUsuario contexto;
    private final HttpServletRequest request;

    private AuditoriaDTO.Response toResponse(Auditoria auditoria) {
        return new AuditoriaDTO.Response(
                auditoria.getAuditoriaId(),
                auditoria.getCodFazenda(),
                auditoria.getAutor(),
                auditoria.getTipoEvento(),
                auditoria.getEntidade(),
                auditoria.getCodRegistro(),
                auditoria.getDtaOperacao(),
                auditoria.getSolicitacao());
    }

    public void registrar(String tipo, String entidade, Long id) {
        registrar(contexto.codFazenda(), contexto.usuario().getLogin(), tipo, entidade, id);
    }

    public void registrarPerfil(Usuario conta) {
        Long fazenda = conta.getFazendas().stream().filter(Fazenda::isAtiva)
                .map(Fazenda::getFazendaId).min(Long::compareTo).orElse(null);
        registrar(fazenda, conta.getLogin(), "ALTERACAO", "Usuario", conta.getUsuarioId());
    }

    private void registrar(Long codFazenda, String autor, String tipo, String entidade, Long id) {
        Auditoria evento = new Auditoria();
        evento.setCodFazenda(codFazenda);
        evento.setAutor(autor);
        evento.setTipoEvento(tipo);
        evento.setEntidade(entidade);
        evento.setCodRegistro(id);
        evento.setSolicitacao(request.getHeader("Idempotency-Key"));
        auditoriaRepository.save(evento);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('PROPRIETARIO')")
    public List<AuditoriaDTO.Response> consultar(
            LocalDate inicio, LocalDate fim, String operacao) {
        if (fim.isBefore(inicio))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período inválido.");
        return auditoriaRepository
                .findByCodFazendaAndDtaOperacaoBetweenOrderByDtaOperacaoDesc(
                        contexto.codFazenda(),
                        inicio.atStartOfDay(ZoneId.of("America/Sao_Paulo")).toInstant(),
                        fim.plusDays(1)
                                .atStartOfDay(ZoneId.of("America/Sao_Paulo"))
                                .toInstant()
                                .minusNanos(1))
                .stream()
                .filter(a -> operacao == null || a.getTipoEvento().equals(operacao))
                .map(this::toResponse)
                .toList();
    }
}

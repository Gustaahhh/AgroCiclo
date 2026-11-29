package com.ufs.gestaofazenda.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufs.gestaofazenda.Config.ContextoUsuario;
import com.ufs.gestaofazenda.DTO.*;
import com.ufs.gestaofazenda.Entity.Trabalho;
import com.ufs.gestaofazenda.Repository.TrabalhoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service @RequiredArgsConstructor
@PreAuthorize("hasAnyRole('PROPRIETARIO','GERENTE_CAMPO')")
public class TrabalhoService {
    private final ContextoUsuario contexto;
    private final TrabalhoRepository repository;
    private final RelatorioService relatorioService;
    private final AlertaService alertaService;
    private final AuditoriaService auditoriaService;
    private final ObjectMapper mapper;

    private <T>T resultado(Long id,String tipo,Class<T> classe) {
        Trabalho t=buscar(id);
        if(!tipo.equals(t.getTipo()) || !"CONCLUIDO".equals(t.getEstado())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Resultado indisponível.");
        try{return mapper.readValue(t.getResultado(),classe);}catch(Exception e){throw new IllegalStateException("Resultado persistido inválido.",e);}
    }

    private Trabalho novo(String tipo,Object pedido) {
        Trabalho t=new Trabalho();t.setTipo(tipo);t.setPedido(json(pedido));t.setCodFazenda(contexto.codFazenda());t.setCodUsuario(contexto.usuario().getUsuarioId());t.setPerfil(contexto.usuario().getPerfil().name());return repository.saveAndFlush(t);
    }

    private Trabalho buscar(Long id) {
        return repository.findByTrabalhoIdAndCodFazendaAndCodUsuario(id,contexto.codFazenda(),contexto.usuario().getUsuarioId()).filter(t->t.getPerfil().equals(contexto.usuario().getPerfil().name())).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Pedido não encontrado."));
    }

    private String json(Object value){try{return mapper.writeValueAsString(value);}catch(Exception e){throw new IllegalStateException("Falha ao registrar pedido.",e);}}

    private TrabalhoDTO.Response response(Trabalho t){return new TrabalhoDTO.Response(t.getTrabalhoId(),t.getTipo(),t.getEstado(),t.getMensagem(),t.getDtaCriacao());}

    private ResponseStatusException erro(String m){return new ResponseStatusException(HttpStatus.BAD_REQUEST,m);}

    @Transactional(readOnly=true)
    public List<TrabalhoDTO.Response> listar() {
        return repository.findAllByCodFazendaAndCodUsuarioOrderByTrabalhoIdDesc(contexto.codFazenda(),contexto.usuario().getUsuarioId()).stream()
                .filter(t->t.getPerfil().equals(contexto.usuario().getPerfil().name())).map(this::response).toList();
    }

    @Transactional @PreAuthorize("hasRole('PROPRIETARIO')")
    public TrabalhoDTO.Response solicitarRelatorio(TrabalhoDTO.RelatorioRequest req) {
        relatorioService.validar(req.tipo(),req.dtaInicio(),req.dtaFim(),req.codSafra(),req.codLote(),req.codAnimal(),req.codTalhao());
        return response(novo("RELATORIO",req));
    }

    @Transactional
    public TrabalhoDTO.Response consultarResumo(TrabalhoDTO.ResumoRequest req) {
        var alertas=alertaService.consultarIntervalo(req.dtaInicio(),req.dtaFim(),req.categoria());
        Trabalho t=novo("RESUMO",req);
        t.setResultado(json(new TrabalhoDTO.ResumoResponse(req,alertas,contexto.usuario().getEmail())));
        t.setEstado("CONCLUIDO");
        return response(repository.saveAndFlush(t));
    }

    @Transactional
    public TrabalhoDTO.Response solicitarEnvio(TrabalhoDTO.EnvioRequest req) {
        var resumo=lerResumo(req.codResumo());
        String email=contexto.usuario().getEmail();
        if(email==null || !email.matches("^[^@ ]+@[^@ ]+[.][^@ ]+$") || !email.equals(resumo.email())) throw erro("Endereço ausente ou alterado. Consulte novamente o resumo.");
        if(resumo.alertas().isEmpty()) throw erro("Nenhum alerta no resumo.");
        // Uma confirmação do mesmo resumo jamais dispara um segundo envio, mesmo com outra chave.
        String pedido=json(req);
        var anterior=repository.findAllByCodFazendaAndCodUsuarioOrderByTrabalhoIdDesc(contexto.codFazenda(),contexto.usuario().getUsuarioId()).stream()
                .filter(t->t.getTipo().equals("EMAIL") && t.getPedido().equals(pedido)).findFirst();
        if(anterior.isPresent()) return response(anterior.get());
        Trabalho t=novo("EMAIL",req);
        auditoriaService.registrar("ENVIO_ALERTAS","Trabalho",t.getTrabalhoId());
        return response(t);
    }

    @Transactional(readOnly=true)
    public TrabalhoDTO.Response consultar(Long id) {return response(buscar(id));}

    @Transactional(readOnly=true) @PreAuthorize("hasRole('PROPRIETARIO')")
    public TrabalhoDTO.RelatorioPronto lerRelatorio(Long id) {return resultado(id,"RELATORIO",TrabalhoDTO.RelatorioPronto.class);}

    @Transactional(readOnly=true)
    public TrabalhoDTO.ResumoResponse lerResumo(Long id) {return resultado(id,"RESUMO",TrabalhoDTO.ResumoResponse.class);}
}

package com.ufs.gestaofazenda.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufs.gestaofazenda.Config.ContextoUsuario;
import com.ufs.gestaofazenda.DTO.TrabalhoDTO;
import com.ufs.gestaofazenda.Entity.Trabalho;
import com.ufs.gestaofazenda.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Component @RequiredArgsConstructor
public class TrabalhoWorker {
    private final TrabalhoRepository repository;
    private final UsuarioRepository usuarios;
    private final ContextoUsuario contexto;
    private final RelatorioService relatorios;
    private final ExportacaoService exportacao;
    private final ObjectMapper mapper;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final PlatformTransactionManager transactionManager;

    @Scheduled(fixedDelayString="${agrociclo.fila.intervalo-ms:2000}")
    public void processar() {
        var tx=new TransactionTemplate(transactionManager);
        Long id=tx.execute(status->{
            Instant agora=Instant.now();
            // Em caso de interrupção não repetir SMTP automaticamente. O pedido continua consultável.
            repository.interrompidos(agora.minus(Duration.ofHours(1)),agora,"Processamento interrompido ou resultado desconhecido; confira antes de nova solicitação.");
            var proximo=repository.findFirstByEstadoOrderByTrabalhoIdAsc("PENDENTE");
            if(proximo.isEmpty())return null;
            Long candidato=proximo.get().getTrabalhoId();
            return repository.assumir(candidato,agora)==1?candidato:null;
        });
        if(id==null)return;
        Trabalho t=repository.findById(id).orElseThrow();
        String resultado=null,mensagem;String estado="CONCLUIDO";
        try{
            String login=tx.execute(status->{var u=usuarios.findById(t.getCodUsuario()).orElseThrow();
                if(!ContextoUsuario.podeAutenticar(u) || !u.getPerfil().name().equals(t.getPerfil()) || u.getFazendas().stream().noneMatch(f->f.isAtiva()&&f.getFazendaId().equals(t.getCodFazenda())))throw new IllegalStateException("Autorização revogada");
                return u.getLogin();});
            SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(login,null,List.of(new SimpleGrantedAuthority("ROLE_"+t.getPerfil()))));
            resultado=contexto.executarTrabalho(t.getCodFazenda(),()->executar(t));
            mensagem="EMAIL".equals(t.getTipo())?"Aceito pelo serviço SMTP; entrega e leitura não comprovadas.":"Relatório disponível.";
        }catch(Exception e){estado="FALHOU";mensagem="EMAIL".equals(t.getTipo())?"Envio não confirmado ou indisponível. Confira com o provedor antes de solicitar novamente.":"Não foi possível gerar o relatório; verifique filtros e autorização.";}
        finally{SecurityContextHolder.clearContext();}
        final String est=estado,res=resultado,msg=mensagem;
        tx.executeWithoutResult(status->repository.concluir(id,est,res,msg,Instant.now()));
    }
    private String executar(Trabalho t){
        try{
            if("RELATORIO".equals(t.getTipo())){
                var req=mapper.readValue(t.getPedido(),TrabalhoDTO.RelatorioRequest.class);
                var r=relatorios.gerar(req.tipo(),req.dtaInicio(),req.dtaFim(),req.codSafra(),req.codLote(),req.codAnimal(),req.codTalhao());
                return mapper.writeValueAsString(new TrabalhoDTO.RelatorioPronto(r,exportacao.pdf(r),exportacao.csv(r)));
            }
            if(!"EMAIL".equals(t.getTipo()))throw new IllegalStateException("Tipo inválido");
            var req=mapper.readValue(t.getPedido(),TrabalhoDTO.EnvioRequest.class);
            var resumo=repository.findByTrabalhoIdAndCodFazendaAndCodUsuario(req.codResumo(),t.getCodFazenda(),t.getCodUsuario()).filter(r->r.getTipo().equals("RESUMO")&&r.getEstado().equals("CONCLUIDO")).orElseThrow();
            var dados=mapper.readValue(resumo.getResultado(),TrabalhoDTO.ResumoResponse.class);
            if(!Objects.equals(contexto.usuario().getEmail(),dados.email()))throw new IllegalStateException("Endereço alterado");
            JavaMailSender sender=mailSender.getIfAvailable();if(sender==null)throw new IllegalStateException("SMTP não configurado");
            SimpleMailMessage msg=new SimpleMailMessage();msg.setTo(dados.email());msg.setSubject("AgroCiclo - alertas preventivos");
            msg.setText(
                "Período: " + dados.filtros().dtaInicio()
                + " a " + dados.filtros().dtaFim()
                + "; categoria: " + Objects.toString(dados.filtros().categoria(), "Todas")
                + "\n"
                + dados.alertas().stream()
                        .map(a -> a.categoria()
                                + " | " + a.motivo()
                                + " | " + Objects.toString(a.dtaReferencia(), "Sem data")
                                + " | registro " + Objects.toString(a.codRegistro(), "—"))
                        .collect(Collectors.joining("\n"))
            );
            sender.send(msg);return "ACEITO";
        }catch(Exception e){throw new IllegalStateException("Falha no trabalho",e);}
    }
}

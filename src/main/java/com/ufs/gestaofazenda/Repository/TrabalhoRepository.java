package com.ufs.gestaofazenda.Repository;

import com.ufs.gestaofazenda.Entity.Trabalho;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.*;

public interface TrabalhoRepository extends JpaRepository<Trabalho,Long> {
    Optional<Trabalho> findFirstByEstadoOrderByTrabalhoIdAsc(String estado);
    Optional<Trabalho> findByTrabalhoIdAndCodFazendaAndCodUsuario(Long id, Long fazenda, Long usuario);
    List<Trabalho> findAllByCodFazendaAndCodUsuarioOrderByTrabalhoIdDesc(Long fazenda, Long usuario);
    @Modifying
    @Query("update Trabalho t set t.estado = 'EM_EXECUCAO', t.dtaAtualizacao = :agora where t.trabalhoId = :id and t.estado = 'PENDENTE'")
    int assumir(@Param("id") Long id, @Param("agora") Instant agora);
    @Modifying
    @Query("update Trabalho t set t.estado = 'FALHOU', t.mensagem = :mensagem, t.dtaAtualizacao = :agora where t.estado = 'EM_EXECUCAO' and t.dtaAtualizacao < :limite")
    int interrompidos(@Param("limite") Instant limite, @Param("agora") Instant agora, @Param("mensagem") String mensagem);
    @Modifying
    @Query("update Trabalho t set t.estado = :estado, t.resultado = :resultado, t.mensagem = :mensagem, t.dtaAtualizacao = :agora where t.trabalhoId = :id and t.estado = 'EM_EXECUCAO'")
    int concluir(@Param("id") Long id, @Param("estado") String estado, @Param("resultado") String resultado, @Param("mensagem") String mensagem, @Param("agora") Instant agora);
}

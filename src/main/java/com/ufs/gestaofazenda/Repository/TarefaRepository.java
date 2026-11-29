package com.ufs.gestaofazenda.Repository;

import com.ufs.gestaofazenda.Entity.Tarefa;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Tarefa e where e.tarefaId = :id")
    Optional<Tarefa> bloquear(@Param("id") Long id);

    List<Tarefa> findByFazenda_FazendaId(Long codFazenda, Pageable pageable);

    List<Tarefa> findByFazenda_FazendaIdAndExecutante_FuncionarioId(
            Long codFazenda, Long codFuncionario, Pageable pageable);

    List<Tarefa> findByFazenda_FazendaId(Long codFazenda);

    Optional<Tarefa> findByTarefaIdAndFazenda_FazendaId(Long id, Long codFazenda);
}

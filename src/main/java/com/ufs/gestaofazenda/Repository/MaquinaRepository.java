package com.ufs.gestaofazenda.Repository;

import com.ufs.gestaofazenda.Entity.Maquina;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface MaquinaRepository extends JpaRepository<Maquina, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Maquina e where e.maquinaId = :id")
    Optional<Maquina> bloquear(@Param("id") Long id);

    List<Maquina> findByFazenda_FazendaId(Long codFazenda, Pageable pageable);

    List<Maquina> findByFazenda_FazendaId(Long codFazenda);

    Optional<Maquina> findByMaquinaIdAndFazenda_FazendaId(Long id, Long codFazenda);

    boolean existsByFazenda_FazendaIdAndIdentificacaoIgnoreCase(Long codFazenda, String valor);
}

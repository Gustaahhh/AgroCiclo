package com.ufs.gestaofazenda.Repository;

import com.ufs.gestaofazenda.Entity.Lancamento;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Lancamento e where e.lancamentoId = :id")
    Optional<Lancamento> bloquear(@Param("id") Long id);

    List<Lancamento> findByFazenda_FazendaId(Long codFazenda, Pageable pageable);

    List<Lancamento> findByFazenda_FazendaId(Long codFazenda);

    Optional<Lancamento> findByLancamentoIdAndFazenda_FazendaId(Long id, Long codFazenda);
}

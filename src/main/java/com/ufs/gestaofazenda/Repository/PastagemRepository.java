package com.ufs.gestaofazenda.Repository;

import com.ufs.gestaofazenda.Entity.Pastagem;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface PastagemRepository extends JpaRepository<Pastagem, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Pastagem e where e.pastagemId = :id")
    Optional<Pastagem> bloquear(@Param("id") Long id);

    List<Pastagem> findByFazenda_FazendaId(Long codFazenda, Pageable pageable);

    List<Pastagem> findByFazenda_FazendaId(Long codFazenda);

    Optional<Pastagem> findByPastagemIdAndFazenda_FazendaId(Long id, Long codFazenda);

    boolean existsByFazenda_FazendaIdAndIdentificacaoIgnoreCase(Long codFazenda, String valor);
}

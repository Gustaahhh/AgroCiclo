package com.ufs.gestaofazenda.Repository;

import com.ufs.gestaofazenda.Entity.Cargo;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface CargoRepository extends JpaRepository<Cargo, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Cargo e where e.cargoId = :id")
    Optional<Cargo> bloquear(@Param("id") Long id);

    List<Cargo> findByFazenda_FazendaId(Long codFazenda, Pageable pageable);

    List<Cargo> findByFazenda_FazendaId(Long codFazenda);

    Optional<Cargo> findByCargoIdAndFazenda_FazendaId(Long id, Long codFazenda);

    boolean existsByFazenda_FazendaIdAndNomeIgnoreCase(Long codFazenda, String valor);
}

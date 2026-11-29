package com.ufs.gestaofazenda.Repository;

import com.ufs.gestaofazenda.Entity.VinculoAnimalLote;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface VinculoAnimalLoteRepository extends JpaRepository<VinculoAnimalLote, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from VinculoAnimalLote e where e.vinculoAnimalLoteId = :id")
    Optional<VinculoAnimalLote> bloquear(@Param("id") Long id);

    List<VinculoAnimalLote> findByFazenda_FazendaId(Long codFazenda, Pageable pageable);

    List<VinculoAnimalLote> findByFazenda_FazendaId(Long codFazenda);

    Optional<VinculoAnimalLote> findByAnimal_AnimalIdAndDtaFimIsNull(Long animalId);

    Optional<VinculoAnimalLote> findFirstByAnimal_AnimalIdOrderByDtaInicioDesc(Long animalId);

    boolean existsByLote_LoteIdAndDtaFimIsNull(Long loteId);

    Optional<VinculoAnimalLote> findByVinculoAnimalLoteIdAndFazenda_FazendaId(
            Long id, Long codFazenda);
}

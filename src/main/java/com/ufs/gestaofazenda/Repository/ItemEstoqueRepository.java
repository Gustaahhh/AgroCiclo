package com.ufs.gestaofazenda.Repository;

import com.ufs.gestaofazenda.Entity.ItemEstoque;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface ItemEstoqueRepository extends JpaRepository<ItemEstoque, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from ItemEstoque e where e.itemEstoqueId = :id")
    Optional<ItemEstoque> bloquear(@Param("id") Long id);

    List<ItemEstoque> findByFazenda_FazendaId(Long codFazenda, Pageable pageable);

    List<ItemEstoque> findByFazenda_FazendaId(Long codFazenda);

    Optional<ItemEstoque> findByItemEstoqueIdAndFazenda_FazendaId(Long id, Long codFazenda);

    boolean existsByFazenda_FazendaIdAndNomeIgnoreCase(Long codFazenda, String valor);
}

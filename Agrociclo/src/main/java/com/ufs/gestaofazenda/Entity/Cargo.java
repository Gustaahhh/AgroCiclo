package com.ufs.gestaofazenda.Entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = "Cargo")
@Table(name = "cargos")
public class Cargo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long cargoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @Column(name = "nome", nullable = false, length = 2000)
    private String nome;

    @Column(name = "atribuicoes", nullable = false, length = 2000)
    private String atribuicoes;

    @Column(name = "custo_hora_referencia", nullable = false, precision = 19, scale = 4)
    private BigDecimal custoHoraReferencia;
    @Column(nullable = false)
    private boolean ativo = true;
}

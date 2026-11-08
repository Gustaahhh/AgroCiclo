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
@Entity(name = "Funcionario")
@Table(name = "funcionarios")
public class Funcionario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long funcionarioId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_cargo", nullable = false)
    private Cargo cargo;

    @Column(name = "nome", nullable = false, length = 2000)
    private String nome;

    @Column(name = "equipe", nullable = true, length = 2000)
    private String equipe;

    @Column(name = "horario_trabalho", nullable = false, length = 2000)
    private String horarioTrabalho;

    @Column(name = "custo_hora_individual", nullable = true, precision = 19, scale = 4)
    private BigDecimal custoHoraIndividual;

    @Column(name = "custo_hora_efetivo", nullable = true, precision = 19, scale = 4)
    private BigDecimal custoHoraEfetivo;

    @Column(name = "ativo", nullable = true)
    private boolean ativo = true;
}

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
@Entity(name = "Animal")
@Table(name = "animais")
public class Animal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long animalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_lote", nullable = false)
    private Lote loteAtual;

    @Column(name = "identificacao", nullable = false, length = 2000)
    private String identificacao;

    @Column(name = "especie", nullable = false, length = 2000)
    private String especie;

    @Column(name = "raca", nullable = false, length = 2000)
    private String raca;

    @Column(name = "peso_inicial_kg", nullable = false, precision = 19, scale = 4)
    private BigDecimal peso;

    @Column(name = "idade_meses", nullable = true)
    private Integer idadeMeses;

    @Column(name = "dta_nascimento", nullable = true)
    private LocalDate dtaNascimento;

    @Column(name = "data_entrada", nullable = false)
    private LocalDate dtaEntrada;

    @Column(name = "observacoes", nullable = true, length = 2000)
    private String observacoes;

    @Column(name = "dta_baixa")
    private LocalDate dtaBaixa;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_baixa", length = 20)
    private MotivoBaixaAnimal motivoBaixa;

    @Column(name = "ativo", nullable = true)
    private boolean ativo = true;
}

package com.ufs.gestaofazenda.Entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.*;
import java.util.*;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = "PlanoManejo")
@Table(name = "planos_manejo")
public class PlanoManejo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long planoManejoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_safra", nullable = false)
    private Safra safra;

    @Column(name = "operacoes", nullable = false, length = 2000)
    private String operacoes;

    @Column(name = "dta_inicio", nullable = false)
    private LocalDate dtaInicio;

    @Column(name = "dta_fim", nullable = false)
    private LocalDate dtaFim;

    @Column(name = "versao", nullable = true)
    private Integer versao = 1;
}

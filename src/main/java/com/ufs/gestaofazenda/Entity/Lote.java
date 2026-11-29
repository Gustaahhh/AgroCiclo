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
@Entity(name = "Lote")
@Table(name = "lotes")
public class Lote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long loteId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_pastagem", nullable = false)
    private Pastagem pastagemAtual;

    @Column(name = "identificacao", nullable = false, length = 2000)
    private String identificacao;

    @Column(name = "data_formacao", nullable = false)
    private LocalDate dtaFormacao;

    @Column(name = "dta_encerramento")
    private LocalDate dtaEncerramento;

    @Column(name = "ativo", nullable = true)
    private boolean ativo = true;
}

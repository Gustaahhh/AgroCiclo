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
@Entity(name = "CalendarioSanitario")
@Table(name = "calendarios_sanitarios")
public class CalendarioSanitario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long calendarioSanitarioId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @Column(name = "especie", nullable = true, length = 2000)
    private String especie;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_lote", nullable = true)
    private Lote lote;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_produto", nullable = false)
    private ItemEstoque produto;

    @Column(name = "acao", nullable = false, length = 2000)
    private String acao;

    @Column(name = "orientacao_tecnica", nullable = false, length = 2000)
    private String orientacaoTecnica;

    @Column(name = "dta_prevista", nullable = true)
    private LocalDate dtaPrevista;

    @Column(name = "intervalo_dias", nullable = true)
    private Integer intervaloDias;
}

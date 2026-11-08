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
@Entity(name = "Aplicacao")
@Table(name = "aplicacoes")
public class Aplicacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long aplicacaoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_partida", nullable = false)
    private PartidaEstoque partida;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_safra", nullable = true)
    private Safra safra;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_animal", nullable = true)
    private Animal animal;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_lote", nullable = true)
    private Lote lote;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_tarefa", nullable = true)
    private Tarefa tarefa;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_manejo", nullable = true)
    private Manejo manejo;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_agendamento", nullable = true)
    private AgendamentoSanitario agendamento;

    @Column(name = "dta_operacao", nullable = false)
    private LocalDate dtaOperacao;

    @Column(name = "quantidade", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantidade;

    @Column(name = "unidade", nullable = false, length = 2000)
    private String unidade;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_responsavel", nullable = false)
    private Funcionario responsavel;

    @Column(name = "dosagem", nullable = true, length = 2000)
    private String dosagem;

    @Column(name = "orientacao_tecnica", nullable = true, length = 2000)
    private String orientacaoTecnica;

    @Column(name = "carencia_dias", nullable = true)
    private Integer carenciaDias;

    @Column(name = "custo", nullable = true, precision = 19, scale = 4)
    private BigDecimal custo;

    @Column(name = "referencia", nullable = false, length = 2000)
    private String referencia;
}

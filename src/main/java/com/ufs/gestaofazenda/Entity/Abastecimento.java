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
@Entity(name = "Abastecimento")
@Table(name = "abastecimentos")
public class Abastecimento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long abastecimentoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_maquina", nullable = false)
    private Maquina maquina;

    @Column(name = "dta_operacao", nullable = false)
    private LocalDate dtaOperacao;

    @Column(name = "litros", nullable = false, precision = 19, scale = 4)
    private BigDecimal litros;

    @Column(name = "custo", nullable = false, precision = 19, scale = 4)
    private BigDecimal custo;

    @Column(name = "leitura", nullable = true, precision = 19, scale = 4)
    private BigDecimal leitura;

    @Column(name = "referencia", nullable = false, length = 2000)
    private String referencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_safra", nullable = true)
    private Safra safra;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_lote", nullable = true)
    private Lote lote;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_tarefa", nullable = true)
    private Tarefa tarefa;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_lancamento", nullable = true)
    private Lancamento lancamento;
}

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
@Entity(name = "Maquina")
@Table(name = "maquinas")
public class Maquina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long maquinaId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @Column(name = "identificacao", nullable = false, length = 2000)
    private String identificacao;

    @Column(name = "modelo", nullable = false, length = 2000)
    private String modelo;

    @Column(name = "ano", nullable = false)
    private Integer ano;

    @Column(name = "chassi", nullable = true, length = 2000)
    private String chassi;

    @Column(name = "abastecivel", nullable = true)
    private boolean abastecivel = false;

    @Column(name = "unidade_medidor", nullable = true, length = 2000)
    private String unidadeMedidor;

    @Column(name = "leitura", nullable = true, precision = 19, scale = 4)
    private BigDecimal leitura = BigDecimal.ZERO;

    @Column(name = "dta_leitura", nullable = true)
    private LocalDate dtaLeitura;
    @Column(nullable = false)
    private boolean ativo = true;
}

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
@Entity(name = "PlanoManutencao")
@Table(name = "planos_manutencao")
public class PlanoManutencao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long planoManutencaoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_maquina", nullable = false)
    private Maquina maquina;

    @Column(name = "servico", nullable = false, length = 2000)
    private String servico;

    @Column(name = "dta_prevista", nullable = true)
    private LocalDate dtaPrevista;

    @Column(name = "limite_medidor", nullable = true, precision = 19, scale = 4)
    private BigDecimal limiteMedidor;

    @Column(name = "concluido", nullable = true)
    private boolean concluido = false;
}

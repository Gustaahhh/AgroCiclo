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
@Entity(name = "Safra")
@Table(name = "safras")
public class Safra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long safraId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_talhao", nullable = false)
    private Talhao talhao;

    @Column(name = "identificacao", nullable = false, length = 2000)
    private String identificacao;

    @Column(name = "cultura", nullable = false, length = 2000)
    private String cultura;

    @Column(name = "variedade", nullable = true, length = 2000)
    private String variedade;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dtaInicio;

    @Column(name = "data_fim_prevista", nullable = true)
    private LocalDate dtaFimPrevista;

    @Column(name = "area_plantada_ha", nullable = false, precision = 19, scale = 4)
    private BigDecimal areaPlantadaHa;

    @Column(name = "status", nullable = true, length = 2000)
    private String status = "PLANEJADA";

    @Column(name = "observacoes", nullable = true, length = 2000)
    private String observacoes;
}

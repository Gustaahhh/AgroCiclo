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
@Entity(name = "ProducaoColheita")
@Table(name = "producoes_colheita")
public class ProducaoColheita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long producaoColheitaId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_safra", nullable = false)
    private Safra safra;

    @Column(name = "dta_operacao", nullable = false)
    private LocalDate dtaOperacao;

    @Column(name = "quantidade", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantidade;

    @Column(name = "unidade", nullable = false, length = 2000)
    private String unidade;

    @Column(name = "justificativa_perda", nullable = true, length = 2000)
    private String justificativaPerda;

    @Column(name = "parcial", nullable = true)
    private boolean parcial = true;
}

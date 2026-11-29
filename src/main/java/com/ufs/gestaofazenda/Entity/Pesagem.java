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
@Entity(name = "Pesagem")
@Table(name = "pesagens_animais")
public class Pesagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long pesagemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_animal", nullable = true)
    private Animal animal;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_lote", nullable = true)
    private Lote lote;

    @Column(name = "data_pesagem", nullable = false)
    private LocalDate dtaPesagem;

    @Column(name = "peso_kg", nullable = false, precision = 19, scale = 4)
    private BigDecimal peso;

    @Column(name = "composicao", nullable = true, length = 2000)
    private String composicao;

    @Column(name = "observacao", nullable = true, length = 2000)
    private String observacao;
}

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
@Entity(name = "ItemEstoque")
@Table(name = "itens_estoque")
public class ItemEstoque {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long itemEstoqueId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @Column(name = "codigo", nullable = true, length = 2000)
    private String codigo;

    @Column(name = "nome", nullable = false, length = 2000)
    private String nome;

    @Column(name = "categoria", nullable = false, length = 2000)
    private String categoria;

    @Column(name = "unidade_medida", nullable = false, length = 2000)
    private String unidadeMedida;

    @Column(name = "estoque_minimo", nullable = false, precision = 19, scale = 4)
    private BigDecimal estoqueMinimo;

    @Column(name = "ativo", nullable = true)
    private boolean ativo = true;
}

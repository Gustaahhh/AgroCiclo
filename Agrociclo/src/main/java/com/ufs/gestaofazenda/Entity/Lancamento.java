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
@Entity(name = "Lancamento")
@Table(name = "lancamentos")
public class Lancamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long lancamentoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @Column(name = "tipo", nullable = false, length = 2000)
    private String tipo;

    @Column(name = "dta_operacao", nullable = false)
    private LocalDate dtaOperacao;

    @Column(name = "descricao", nullable = false, length = 2000)
    private String descricao;

    @Column(name = "categoria", nullable = false, length = 2000)
    private String categoria;

    @Column(name = "referencia", nullable = false, length = 2000)
    private String referencia;

    @Column(name = "emitente", nullable = false, length = 2000)
    private String emitente;

    @Column(name = "valor", nullable = false, precision = 19, scale = 4)
    private BigDecimal valor;

    @Column(name = "valor_liquidado", nullable = true, precision = 19, scale = 4)
    private BigDecimal valorLiquidado = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_safra", nullable = true)
    private Safra safra;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_lote", nullable = true)
    private Lote lote;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_tarefa", nullable = true)
    private Tarefa tarefa;

    @Column(name = "compra_estoque", nullable = true)
    private boolean compraEstoque = false;

    @Column(name="cod_producao_colheita") public Long codProducaoColheita;
    @Column(name="cod_producao_pecuaria") public Long codProducaoPecuaria;
    @Column(name="produto",length=2000) public String produto;

    @Column(name = "aviso_carencia", nullable = true, length = 2000)
    private String avisoCarencia;
}

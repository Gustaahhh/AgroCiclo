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
@Entity(name = "MovimentacaoEstoque")
@Table(name = "movimentacoes_estoque")
public class MovimentacaoEstoque {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long movimentacaoEstoqueId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_partida", nullable = false)
    private PartidaEstoque partida;

    @Column(name = "tipo", nullable = false, length = 2000)
    private String tipo;

    @Column(name = "quantidade", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantidade;

    @Column(name = "data_operacao", nullable = false)
    private LocalDate dtaOperacao;

    @Column(name = "motivo", nullable = false, length = 2000)
    private String motivo;

    @Column(name = "valor_total_origem", nullable = true, precision = 19, scale = 4)
    private BigDecimal valorTotalOrigem;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_safra", nullable = true)
    private Safra safra;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_lote", nullable = true)
    private Lote lote;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_tarefa", nullable = true)
    private Tarefa tarefa;

    @Column(name = "referencia_origem", nullable = true, length = 2000)
    private String referenciaOrigem;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_responsavel", nullable = true)
    private Funcionario responsavel;
}

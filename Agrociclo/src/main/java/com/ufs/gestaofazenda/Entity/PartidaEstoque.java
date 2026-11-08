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
@Entity(name = "PartidaEstoque")
@Table(name = "partidas_estoque")
public class PartidaEstoque {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long partidaEstoqueId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_item_estoque", nullable = false)
    private ItemEstoque item;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_compra", nullable = true)
    private Compra compra;

    @Column(name = "codigo_lote", nullable = true, length = 2000)
    private String codigoLote;

    @Column(name = "data_entrada", nullable = false)
    private LocalDate dtaEntrada;

    @Column(name = "data_validade", nullable = true)
    private LocalDate dtaValidade;

    @Column(name = "quantidade_inicial", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantidadeInicial;

    @Column(name = "quantidade_atual", nullable = true, precision = 19, scale = 4)
    private BigDecimal quantidadeAtual;

    @Column(name = "valor_unitario_origem", nullable = false, precision = 19, scale = 4)
    private BigDecimal valorUnitarioOrigem;

    @Column(name = "referencia_origem", nullable = true, length = 2000)
    private String referenciaOrigem;
}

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
@Entity(name = "Tarefa")
@Table(name = "tarefas")
public class Tarefa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long tarefaId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_executante", nullable = false)
    private Funcionario executante;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_safra", nullable = true)
    private Safra safra;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cod_lote", nullable = true)
    private Lote lote;

    @Column(name = "atividade", nullable = false, length = 2000)
    private String atividade;

    @Column(name = "local", nullable = false, length = 2000)
    private String local;

    @Column(name = "dta_inicio_previsto", nullable = false)
    private LocalDateTime dtaInicioPrevisto;

    @Column(name = "dta_fim_previsto", nullable = false)
    private LocalDateTime dtaFimPrevisto;

    @Column(name = "status", nullable = true, length = 2000)
    private String status = "PENDENTE";

    @Column(name = "dta_inicio_real", nullable = true)
    private LocalDateTime dtaInicioReal;

    @Column(name = "dta_fim_real", nullable = true)
    private LocalDateTime dtaFimReal;

    @Column(name = "taxa_preservada", nullable = true, precision = 19, scale = 4)
    private BigDecimal taxaPreservada;

    @Column(name = "duracao_horas", nullable = true, precision = 19, scale = 4)
    private BigDecimal duracaoHoras;

    @Column(name = "custo_mao_obra", nullable = true, precision = 19, scale = 4)
    private BigDecimal custoMaoObra;

    @Column(name = "observacoes", nullable = true, length = 2000)
    private String observacoes;
}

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
@Entity(name = "ConfiguracaoAlerta")
@Table(name = "configuracoes_alerta")
public class ConfiguracaoAlerta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long configuracaoAlertaId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @Column(name = "dias_vacina", nullable = false)
    private Integer diasVacina;

    @Column(name = "dias_validade", nullable = false)
    private Integer diasValidade;

    @Column(name = "dias_manutencao", nullable = false)
    private Integer diasManutencao;

    @Column(name = "margem_horas", nullable = false, precision = 19, scale = 4)
    private BigDecimal margemHoras;

    @Column(name = "margem_km", nullable = false, precision = 19, scale = 4)
    private BigDecimal margemKm;
    @Column(nullable = false)
    private boolean ativo = true;
}

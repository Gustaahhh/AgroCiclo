package com.ufs.gestaofazenda.Entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.*;
import java.util.*;

@Getter
@Setter
@NoArgsConstructor
@Entity(name = "VersaoLimites")
@Table(name = "versoes_limites")
public class VersaoLimites {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long versaoLimitesId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_talhao", nullable = false)
    private Talhao talhao;

    @Column(name = "descricao_limites", nullable = true, length = 2000)
    private String descricaoLimites;

    @Column(name = "dta_registro", nullable = true)
    private Instant dtaRegistro = Instant.now();
}

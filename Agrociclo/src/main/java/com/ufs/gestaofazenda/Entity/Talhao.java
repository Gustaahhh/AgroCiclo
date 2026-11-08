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
@Entity(name = "Talhao")
@Table(name = "talhoes")
public class Talhao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long talhaoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @Column(name = "identificacao", nullable = false, length = 2000)
    private String identificacao;

    @Column(name = "area_hectares", nullable = false, precision = 19, scale = 4)
    private BigDecimal areaHectares;

    @Column(name = "localizacao", nullable = true, length = 2000)
    private String localizacao;

    @Column(name = "descricao_limites", nullable = true, length = 2000)
    private String descricaoLimites;

    @Column(name = "criado_em", nullable = true)
    private Instant dtaCadastro = Instant.now();
    @Column(nullable = false)
    private boolean ativo = true;
}

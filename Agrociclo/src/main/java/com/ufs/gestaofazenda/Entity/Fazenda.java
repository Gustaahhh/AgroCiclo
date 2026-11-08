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
@Entity(name = "Fazenda")
@Table(name = "propriedades")
public class Fazenda {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long fazendaId;

    @Column(name = "nome", nullable = false, length = 2000)
    private String nome;

    @Column(name = "area_hectares", nullable = false, precision = 19, scale = 4)
    private BigDecimal areaHectares;

    @Column(name = "localizacao", nullable = false, length = 2000)
    private String localizacao;

    @Column(name = "responsavel", nullable = false, length = 2000)
    private String responsavel;

    @Column(name = "ativa", nullable = true)
    private boolean ativa = true;

    @Column(name = "criada_em", nullable = true)
    private Instant dtaCadastro = Instant.now();
}

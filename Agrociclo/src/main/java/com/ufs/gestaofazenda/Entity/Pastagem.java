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
@Entity(name = "Pastagem")
@Table(name = "pastagens")
public class Pastagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long pastagemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_fazenda", nullable = false)
    private Fazenda fazenda;

    @Column(name = "identificacao", nullable = false, length = 2000)
    private String identificacao;

    @Column(name = "descricao", nullable = false, length = 2000)
    private String descricao;

    @Column(name = "ativa", nullable = true)
    private boolean ativa = true;
}

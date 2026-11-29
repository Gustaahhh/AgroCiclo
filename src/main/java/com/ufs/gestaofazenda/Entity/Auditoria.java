package com.ufs.gestaofazenda.Entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "auditorias")
public class Auditoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long auditoriaId;

    @Column(name = "cod_fazenda")
    private Long codFazenda;

    private String autor;
    private String tipoEvento;
    private String entidade;

    @Column(name = "registro_id")
    private Long codRegistro;

    @Column(name = "ocorrido_em")
    private Instant dtaOperacao = Instant.now();

    private String solicitacao;
}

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
@Table(
        name = "solicitacoes",
        uniqueConstraints =
                @UniqueConstraint(columnNames = {"cod_fazenda", "cod_usuario", "chave"}))
public class Solicitacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long solicitacaoId;

    @Column(name = "cod_fazenda", nullable = false)
    private Long codFazenda;

    @Column(name = "cod_usuario", nullable = false)
    private Long codUsuario;

    @Column(nullable = false, length = 200)
    private String chave;

    @Column(nullable = false, length = 64)
    private String impressao;

    @Column(nullable = false, length = 30)
    private String perfil;

    @Column(nullable = false)
    private int status;

    @Column(columnDefinition = "text")
    private String resposta;

    @Column(nullable = false)
    private Instant dtaOperacao = Instant.now();
}

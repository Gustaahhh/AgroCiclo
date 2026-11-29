package com.ufs.gestaofazenda.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

/** Pedido persistido e resultado imutável. Nunca armazena senha ou sessão HTTP. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="trabalhos")
public class Trabalho {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id")
    private Long trabalhoId;
    @Column(name="cod_fazenda",nullable=false) private Long codFazenda;
    @Column(name="cod_usuario",nullable=false) private Long codUsuario;
    @Column(nullable=false,length=30) private String perfil;
    @Column(nullable=false,length=30) private String tipo;
    @Column(nullable=false,length=20) private String estado = "PENDENTE";
    @Column(nullable=false,columnDefinition="text") private String pedido;
    @Column(columnDefinition="text") private String resultado;
    @Column(columnDefinition="text") private String mensagem;
    @Column(name="dta_criacao",nullable=false) private Instant dtaCriacao = Instant.now();
    @Column(name="dta_atualizacao",nullable=false) private Instant dtaAtualizacao = Instant.now();
}

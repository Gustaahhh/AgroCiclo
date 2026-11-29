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
@Entity(name = "Usuario")
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long usuarioId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cod_funcionario", unique = true)
    private Funcionario funcionario;

    @Column(name = "login", nullable = false, length = 254)
    private String login;

    @Column(name = "versao_credenciais", nullable = false)
    private long versaoCredenciais;

    @Column(name = "senha_hash", nullable = false, length = 2000)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Perfil perfil;

    @Column(name = "ativo", nullable = true)
    private boolean ativo = true;

    @Column(name = "criado_em", nullable = true)
    private Instant dtaCadastro = Instant.now();

    @ManyToMany
    @JoinTable(
            name = "usuarios_fazendas",
            joinColumns = @JoinColumn(name = "cod_usuario"),
            inverseJoinColumns = @JoinColumn(name = "cod_fazenda"))
    private Set<Fazenda> fazendas = new HashSet<>();

    @Column(length = 254)
    private String email;

    @Column(name = "nome_proprietario", length = 140)
    private String nomeProprietario;
}

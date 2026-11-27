package br.com.planosdevoo.gestao.infra.security;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Usuário que se autentica na API (HTTP Basic). A senha é guardada como hash ({bcrypt}...). */
@Entity
@Table(name = "usuario")
public class UsuarioJpaEntity {

    @Id
    @Column(name = "login", length = 50)
    private String login;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "senha", nullable = false)
    private String senha;

    protected UsuarioJpaEntity() {
    }

    public String getLogin() {
        return login;
    }

    public String getNome() {
        return nome;
    }

    public String getSenha() {
        return senha;
    }
}

package br.com.planosdevoo.gestao.infra.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/** Carrega os usuários da tabela {@code usuario} para a autenticação HTTP Basic. */
@Component
public class UsuariosDoBanco implements UserDetailsService {

    private final UsuarioSpringDataRepository usuarios;

    public UsuariosDoBanco(UsuarioSpringDataRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String login) {
        UsuarioJpaEntity usuario = usuarios.findById(login)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário " + login + " não encontrado."));
        return User.withUsername(usuario.getLogin()).password(usuario.getSenha()).authorities("USUARIO").build();
    }
}

package br.com.planosdevoo.gestao.infra.security;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioSpringDataRepository extends JpaRepository<UsuarioJpaEntity, String> {
}

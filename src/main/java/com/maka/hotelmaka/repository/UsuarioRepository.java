package com.maka.hotelmaka.repository;

import com.maka.hotelmaka.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUsuario(String usuario);

    Optional<Usuario> findByUsuarioAndClaveAndRol(String usuario, String clave, String rol);
}
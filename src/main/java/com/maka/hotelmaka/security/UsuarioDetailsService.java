package com.maka.hotelmaka.security;

import com.maka.hotelmaka.entity.Usuario;
import com.maka.hotelmaka.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByUsuario(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String rol = usuario.getRol().equalsIgnoreCase("Administrador")
                ? "ADMIN"
                : "RECEPCIONISTA";

        return User.builder()
                .username(usuario.getUsuario())
                .password(usuario.getClave())
                .roles(rol)
                .build();
    }
}
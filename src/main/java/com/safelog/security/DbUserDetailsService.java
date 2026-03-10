package com.safelog.security;

import com.safelog.model.Usuario;
import com.safelog.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DbUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public DbUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {

        String value = login.trim();

        Usuario user = usuarioRepository
                .findByUsernameOrEmail(value, value)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Usuário ou e-mail não encontrado")
                );

        String role = user.getRole();
        if (role == null || role.isBlank()) {
            role = "FUNCIONARIO";
        }

        String roleWithPrefix =
                role.startsWith("ROLE_") ? role : "ROLE_" + role;

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername()) // sempre username internamente
                .password(user.getSenhaHash())
                .authorities(List.of(new SimpleGrantedAuthority(roleWithPrefix)))
                .disabled(!user.isAtivo())
                .build();
    }
}

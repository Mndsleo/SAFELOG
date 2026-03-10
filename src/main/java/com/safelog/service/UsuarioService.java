package com.safelog.service;

import com.safelog.model.Usuario;
import com.safelog.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void cadastrar(String username, String email, String senha) {
        String u = username == null ? "" : username.trim();
        String e = email == null ? "" : email.trim().toLowerCase();

        if (u.isBlank() || e.isBlank() || senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Preencha todos os campos.");
        }
        if (usuarioRepository.existsByUsername(u)) {
            throw new IllegalArgumentException("Esse usuário já existe.");
        }
        if (usuarioRepository.existsByEmail(e)) {
            throw new IllegalArgumentException("Esse e-mail já existe.");
        }

        String hash = passwordEncoder.encode(senha);
        Usuario novo = new Usuario(u, e, hash, "FUNCIONARIO");
        usuarioRepository.save(novo);
    }
}
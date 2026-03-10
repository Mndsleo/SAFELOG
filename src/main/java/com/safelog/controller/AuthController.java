package com.safelog.controller;

import com.safelog.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/cadastro")
    public String cadastro() {
        return "auth/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastroPost(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String senha,
            @RequestParam String confirmarSenha,
            Model model
    ) {
        if (!senha.equals(confirmarSenha)) {
            model.addAttribute("erro", "As senhas não conferem.");
            return "auth/cadastro";
        }

        try {
            usuarioService.cadastrar(username, email, senha);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("erro", ex.getMessage());
            return "auth/cadastro";
        }
    }
}

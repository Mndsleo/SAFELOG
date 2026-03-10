package com.safelog.controller;

import com.safelog.model.Usuario;
import com.safelog.repository.UsuarioRepository;
import com.safelog.service.AdminUsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private final AdminUsuarioService adminUsuarioService;
    private final UsuarioRepository usuarioRepository;

    public AdminUsuarioController(AdminUsuarioService adminUsuarioService,
                                  UsuarioRepository usuarioRepository) {
        this.adminUsuarioService = adminUsuarioService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", adminUsuarioService.listarTodos());
        return "admin/usuarios";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("usuario", new Usuario());
        carregarCombos(model);
        model.addAttribute("modo", "novo");
        return "admin/usuario-form";
    }

    @PostMapping("/novo")
    public String salvarNovo(@RequestParam String username,
                             @RequestParam String email,
                             @RequestParam String senha,
                             @RequestParam String role,
                             @RequestParam(defaultValue = "false") boolean ativo,
                             @RequestParam(required = false) Long areaId,
                             @RequestParam(required = false) Long departamentoId,
                             @RequestParam(required = false) Long gestorVinculadoId,
                             Principal principal,
                             Model model) {
        try {
            Usuario adminLogado = usuarioRepository.findByUsername(principal.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Usuário logado não encontrado."));

            adminUsuarioService.criar(
                    username,
                    email,
                    senha,
                    role,
                    ativo,
                    areaId,
                    departamentoId,
                    gestorVinculadoId,
                    adminLogado
            );

            return "redirect:/admin/usuarios";
        } catch (IllegalArgumentException ex) {
            Usuario usuario = new Usuario();
            usuario.setUsername(username);
            usuario.setEmail(email);
            usuario.setRole(role);
            usuario.setAtivo(ativo);

            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("usuario", usuario);
            model.addAttribute("areaSelecionadaId", areaId);
            model.addAttribute("departamentoSelecionadoId", departamentoId);
            model.addAttribute("gestorSelecionadoId", gestorVinculadoId);
            carregarCombos(model);
            model.addAttribute("modo", "novo");
            return "admin/usuario-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Usuario usuario = adminUsuarioService.buscarPorId(id);

        model.addAttribute("usuario", usuario);
        model.addAttribute("areaSelecionadaId", usuario.getArea() != null ? usuario.getArea().getId() : null);
        model.addAttribute("departamentoSelecionadoId", usuario.getDepartamento() != null ? usuario.getDepartamento().getId() : null);
        model.addAttribute("gestorSelecionadoId", usuario.getGestorVinculado() != null ? usuario.getGestorVinculado().getId() : null);
        carregarCombos(model);
        model.addAttribute("modo", "editar");
        return "admin/usuario-form";
    }

    @PostMapping("/{id}/editar")
    public String salvarEdicao(@PathVariable Long id,
                               @RequestParam String username,
                               @RequestParam String email,
                               @RequestParam(required = false) String senha,
                               @RequestParam String role,
                               @RequestParam(defaultValue = "false") boolean ativo,
                               @RequestParam(required = false) Long areaId,
                               @RequestParam(required = false) Long departamentoId,
                               @RequestParam(required = false) Long gestorVinculadoId,
                               Model model) {
        try {
            adminUsuarioService.atualizar(id, username, email, senha, role, ativo, areaId, departamentoId, gestorVinculadoId);
            return "redirect:/admin/usuarios";
        } catch (IllegalArgumentException ex) {
            Usuario usuario = adminUsuarioService.buscarPorId(id);
            usuario.setUsername(username);
            usuario.setEmail(email);
            usuario.setRole(role);
            usuario.setAtivo(ativo);

            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("usuario", usuario);
            model.addAttribute("areaSelecionadaId", areaId);
            model.addAttribute("departamentoSelecionadoId", departamentoId);
            model.addAttribute("gestorSelecionadoId", gestorVinculadoId);
            carregarCombos(model);
            model.addAttribute("modo", "editar");
            return "admin/usuario-form";
        }
    }

    @PostMapping("/{id}/desativar")
    public String desativar(@PathVariable Long id) {
        adminUsuarioService.desativar(id);
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/reativar")
    public String reativar(@PathVariable Long id) {
        adminUsuarioService.reativar(id);
        return "redirect:/admin/usuarios";
    }

    private void carregarCombos(Model model) {
        model.addAttribute("areas", adminUsuarioService.listarAreasAtivas());
        model.addAttribute("departamentos", adminUsuarioService.listarDepartamentosAtivos());
        model.addAttribute("gestores", adminUsuarioService.listarGestoresAtivos());
    }
}

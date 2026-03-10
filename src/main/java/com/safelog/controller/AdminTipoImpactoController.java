package com.safelog.controller;

import com.safelog.model.TipoImpacto;
import com.safelog.service.AdminTipoImpactoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/tipos-impacto")
public class AdminTipoImpactoController {

    private final AdminTipoImpactoService adminTipoImpactoService;

    public AdminTipoImpactoController(AdminTipoImpactoService adminTipoImpactoService) {
        this.adminTipoImpactoService = adminTipoImpactoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("tiposImpacto", adminTipoImpactoService.listarTodos());
        return "admin/tipos-impacto";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("tipoImpacto", new TipoImpacto());
        model.addAttribute("modo", "novo");
        return "admin/tipo-impacto-form";
    }

    @PostMapping("/novo")
    public String salvarNovo(@RequestParam String nome,
                             @RequestParam(defaultValue = "false") boolean ativo,
                             Model model) {
        try {
            adminTipoImpactoService.criar(nome, ativo);
            return "redirect:/admin/tipos-impacto";
        } catch (IllegalArgumentException ex) {
            TipoImpacto tipo = new TipoImpacto();
            tipo.setNome(nome);
            tipo.setAtivo(ativo);

            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("tipoImpacto", tipo);
            model.addAttribute("modo", "novo");
            return "admin/tipo-impacto-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("tipoImpacto", adminTipoImpactoService.buscarPorId(id));
        model.addAttribute("modo", "editar");
        return "admin/tipo-impacto-form";
    }

    @PostMapping("/{id}/editar")
    public String salvarEdicao(@PathVariable Long id,
                               @RequestParam String nome,
                               @RequestParam(defaultValue = "false") boolean ativo,
                               Model model) {
        try {
            adminTipoImpactoService.atualizar(id, nome, ativo);
            return "redirect:/admin/tipos-impacto";
        } catch (IllegalArgumentException ex) {
            TipoImpacto tipo = adminTipoImpactoService.buscarPorId(id);
            tipo.setNome(nome);
            tipo.setAtivo(ativo);

            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("tipoImpacto", tipo);
            model.addAttribute("modo", "editar");
            return "admin/tipo-impacto-form";
        }
    }

    @PostMapping("/{id}/desativar")
    public String desativar(@PathVariable Long id) {
        adminTipoImpactoService.desativar(id);
        return "redirect:/admin/tipos-impacto";
    }

    @PostMapping("/{id}/reativar")
    public String reativar(@PathVariable Long id) {
        adminTipoImpactoService.reativar(id);
        return "redirect:/admin/tipos-impacto";
    }
}

package com.safelog.controller;

import com.safelog.model.Area;
import com.safelog.service.AdminAreaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/areas")
public class AdminAreaController {

    private final AdminAreaService adminAreaService;

    public AdminAreaController(AdminAreaService adminAreaService) {
        this.adminAreaService = adminAreaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("areas", adminAreaService.listarTodas());
        return "admin/areas";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("area", new Area());
        model.addAttribute("modo", "novo");
        return "admin/area-form";
    }

    @PostMapping("/novo")
    public String salvarNovo(@RequestParam String nome,
                             @RequestParam(defaultValue = "false") boolean ativo,
                             Model model) {
        try {
            adminAreaService.criar(nome, ativo);
            return "redirect:/admin/areas";
        } catch (IllegalArgumentException ex) {
            Area area = new Area();
            area.setNome(nome);
            area.setAtivo(ativo);

            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("area", area);
            model.addAttribute("modo", "novo");
            return "admin/area-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("area", adminAreaService.buscarPorId(id));
        model.addAttribute("modo", "editar");
        return "admin/area-form";
    }

    @PostMapping("/{id}/editar")
    public String salvarEdicao(@PathVariable Long id,
                               @RequestParam String nome,
                               @RequestParam(defaultValue = "false") boolean ativo,
                               Model model) {
        try {
            adminAreaService.atualizar(id, nome, ativo);
            return "redirect:/admin/areas";
        } catch (IllegalArgumentException ex) {
            Area area = adminAreaService.buscarPorId(id);
            area.setNome(nome);
            area.setAtivo(ativo);

            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("area", area);
            model.addAttribute("modo", "editar");
            return "admin/area-form";
        }
    }

    @PostMapping("/{id}/desativar")
    public String desativar(@PathVariable Long id) {
        adminAreaService.desativar(id);
        return "redirect:/admin/areas";
    }

    @PostMapping("/{id}/reativar")
    public String reativar(@PathVariable Long id) {
        adminAreaService.reativar(id);
        return "redirect:/admin/areas";
    }
}

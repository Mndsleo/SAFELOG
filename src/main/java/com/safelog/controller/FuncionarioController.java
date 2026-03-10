package com.safelog.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/funcionario")
public class FuncionarioController {

    @GetMapping("/sucesso")
    public String sucesso(@RequestParam(required = false) String protocolo, Model model) {
        model.addAttribute("protocolo",
                (protocolo == null || protocolo.isBlank()) ? "---" : protocolo);

        return "funcionario/sucesso";
    }
}
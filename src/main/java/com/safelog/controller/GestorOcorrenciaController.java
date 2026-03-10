package com.safelog.controller;

import com.safelog.model.Ocorrencia;
import com.safelog.model.StatusOcorrencia;
import com.safelog.service.GestorOcorrenciaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/gestor/ocorrencias")
public class GestorOcorrenciaController {

    private final GestorOcorrenciaService gestorOcorrenciaService;

    public GestorOcorrenciaController(GestorOcorrenciaService gestorOcorrenciaService) {
        this.gestorOcorrenciaService = gestorOcorrenciaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String relatorio,
                         @RequestParam(required = false) String status,
                         @RequestParam(required = false) String tipoEvento,
                         @RequestParam(required = false) String dataInicio,
                         @RequestParam(required = false) String dataFim,
                         Principal principal,
                         Model model) {

        String username = principal.getName();

        List<Ocorrencia> ocorrencias = gestorOcorrenciaService.listarDoGestor(username);
        List<Ocorrencia> ocorrenciasRelatorio = null;

        if (relatorio != null && !relatorio.isBlank()) {
            LocalDate inicio = (dataInicio != null && !dataInicio.isBlank()) ? LocalDate.parse(dataInicio) : null;
            LocalDate fim = (dataFim != null && !dataFim.isBlank()) ? LocalDate.parse(dataFim) : null;

            ocorrenciasRelatorio = gestorOcorrenciaService.gerarRelatorio(
                    username,
                    relatorio,
                    status,
                    tipoEvento,
                    inicio,
                    fim
            );

            model.addAttribute("relatorioAtivo", true);
            model.addAttribute("relatorio", relatorio);
            model.addAttribute("statusSelecionado", status);
            model.addAttribute("tipoEventoSelecionado", tipoEvento);
            model.addAttribute("dataInicio", dataInicio);
            model.addAttribute("dataFim", dataFim);

            model.addAttribute("totalOcorrencias", ocorrenciasRelatorio.size());
            model.addAttribute("totalNovo", gestorOcorrenciaService.contarPorStatus(ocorrenciasRelatorio, StatusOcorrencia.NOVO));
            model.addAttribute("totalEmAnalise", gestorOcorrenciaService.contarPorStatus(ocorrenciasRelatorio, StatusOcorrencia.EM_ANALISE));
            model.addAttribute("totalEncerrado", gestorOcorrenciaService.contarPorStatus(ocorrenciasRelatorio, StatusOcorrencia.ENCERRADO));

            model.addAttribute("totalAcaoInsegura", gestorOcorrenciaService.contarPorTipo(ocorrenciasRelatorio, "acao-insegura"));
            model.addAttribute("totalCondicaoInsegura", gestorOcorrenciaService.contarPorTipo(ocorrenciasRelatorio, "condicao-insegura"));
            model.addAttribute("totalQuaseAcidente", gestorOcorrenciaService.contarPorTipo(ocorrenciasRelatorio, "quase-acidente"));
            model.addAttribute("totalAcidente", gestorOcorrenciaService.contarPorTipo(ocorrenciasRelatorio, "acidente"));
        } else {
            model.addAttribute("relatorioAtivo", false);
        }

        model.addAttribute("ocorrencias", ocorrencias);
        model.addAttribute("ocorrenciasRelatorio", ocorrenciasRelatorio);
        model.addAttribute("statusValores", StatusOcorrencia.values());

        return "gestor/ocorrencias";
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Principal principal, Model model) {
        Ocorrencia ocorrencia = gestorOcorrenciaService.buscarPorId(id);

        if (ocorrencia.getRevisor() == null || !ocorrencia.getRevisor().equalsIgnoreCase(principal.getName())) {
            return "redirect:/gestor/ocorrencias";
        }

        model.addAttribute("ocorrencia", ocorrencia);
        model.addAttribute("statusValores", StatusOcorrencia.values());
        model.addAttribute("tipoEventoLabel", labelTipo(ocorrencia.getTipoEvento()));
        model.addAttribute("showDanoPatrimonial", ocorrencia.isPossuiDanoPatrimonial());
        return "gestor/ocorrencia-detalhe";
    }

    @PostMapping("/{id}/analisar")
    public String analisar(@PathVariable Long id,
                           @RequestParam String status,
                           @RequestParam(required = false) String decisaoGestor,
                           Principal principal,
                           Model model) {
        try {
            gestorOcorrenciaService.atualizarAnalise(
                    id,
                    principal.getName(),
                    StatusOcorrencia.valueOf(status),
                    decisaoGestor
            );
            return "redirect:/gestor/ocorrencias/" + id + "?salvo";
        } catch (IllegalArgumentException ex) {
            Ocorrencia ocorrencia = gestorOcorrenciaService.buscarPorId(id);
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("ocorrencia", ocorrencia);
            model.addAttribute("statusValores", StatusOcorrencia.values());
            model.addAttribute("tipoEventoLabel", labelTipo(ocorrencia.getTipoEvento()));
            model.addAttribute("showDanoPatrimonial", ocorrencia.isPossuiDanoPatrimonial());
            return "gestor/ocorrencia-detalhe";
        }
    }

    private String labelTipo(String tipo) {
        if (tipo == null) return "Evento";
        return switch (tipo) {
            case "acao-insegura" -> "Ação Insegura";
            case "condicao-insegura" -> "Condição Insegura";
            case "quase-acidente" -> "Quase Acidente";
            case "acidente" -> "Acidente";
            default -> "Evento";
        };
    }
}

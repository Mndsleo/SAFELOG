package com.safelog.controller;

import com.safelog.dto.OcorrenciaWizardDTO;
import com.safelog.model.Usuario;
import com.safelog.repository.AreaRepository;
import com.safelog.repository.DepartamentoRepository;
import com.safelog.repository.RegraSegurancaRepository;
import com.safelog.repository.TipoImpactoRepository;
import com.safelog.repository.UsuarioRepository;
import com.safelog.service.OcorrenciaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/funcionario/novo-evento")
@SessionAttributes("ocorrenciaWizard")
public class OcorrenciaWizardController {

    private final OcorrenciaService ocorrenciaService;
    private final UsuarioRepository usuarioRepository;
    private final RegraSegurancaRepository regraSegurancaRepository;
    private final DepartamentoRepository departamentoRepository;
    private final AreaRepository areaRepository;
    private final TipoImpactoRepository tipoImpactoRepository;

    public OcorrenciaWizardController(OcorrenciaService ocorrenciaService,
                                      UsuarioRepository usuarioRepository,
                                      RegraSegurancaRepository regraSegurancaRepository,
                                      DepartamentoRepository departamentoRepository,
                                      AreaRepository areaRepository,
                                      TipoImpactoRepository tipoImpactoRepository) {
        this.ocorrenciaService = ocorrenciaService;
        this.usuarioRepository = usuarioRepository;
        this.regraSegurancaRepository = regraSegurancaRepository;
        this.departamentoRepository = departamentoRepository;
        this.areaRepository = areaRepository;
        this.tipoImpactoRepository = tipoImpactoRepository;
    }

    @ModelAttribute("ocorrenciaWizard")
    public OcorrenciaWizardDTO wizard() {
        OcorrenciaWizardDTO dto = new OcorrenciaWizardDTO();
        dto.setAnonimo(true);
        dto.setModoReporte("anonimo");
        dto.setDataOcorrencia(LocalDate.now());
        dto.setDataReporte(LocalDate.now());
        return dto;
    }

    private void common(Model model, OcorrenciaWizardDTO dto, int step) {
        model.addAttribute("activeStep", step);
        model.addAttribute("tipoEventoLabel", labelTipo(dto.getTipoEvento()));
        model.addAttribute("showDanoPatrimonial", dto.isPossuiDanoPatrimonial());
    }

    private Usuario getUsuarioLogado(Principal principal) {
        if (principal == null || principal.getName() == null) return null;
        return usuarioRepository.findByUsername(principal.getName()).orElse(null);
    }

    private void preencherDadosFixosDoFuncionario(OcorrenciaWizardDTO dto, Usuario usuario) {
        if (usuario == null) return;

        dto.setNome(usuario.getUsername());
        dto.setEmail(usuario.getEmail());

        if (usuario.getGestorVinculado() != null) {
            dto.setRevisor(usuario.getGestorVinculado().getUsername());

            if (usuario.getGestorVinculado().getArea() != null) {
                dto.setArea(usuario.getGestorVinculado().getArea().getNome());
            }
        }
    }

    private void aplicarModoReporte(OcorrenciaWizardDTO dto, Usuario usuario) {
        if (usuario != null && usuario.getGestorVinculado() != null) {
            dto.setRevisor(usuario.getGestorVinculado().getUsername());
        }

        if (dto.isAnonimo()) {
            dto.setModoReporte("anonimo");
            dto.setNome(null);
            dto.setMatricula(null);
            dto.setEmail(null);
        } else {
            dto.setModoReporte("sso");
            preencherDadosFixosDoFuncionario(dto, usuario);
        }
    }

    private boolean possuiImpactoDanoPatrimonial(List<String> impactos) {
        if (impactos == null) return false;
        return impactos.stream().anyMatch(i -> i != null && i.equalsIgnoreCase("DANO PATRIMONIAL"));
    }

    @GetMapping("/01")
    public String step01(@ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                         Model model) {
        model.addAttribute("activeStep", 1);
        model.addAttribute("tipoEventoLabel", labelTipo(dto.getTipoEvento()));
        model.addAttribute("showDanoPatrimonial", false);
        return "funcionario/novo-evento-01-tipo";
    }

    @GetMapping("/02")
    public String step02(@RequestParam(name = "tipo", required = false) String tipo,
                         @ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                         Model model) {

        if (tipo == null || tipo.isBlank()) {
            return "redirect:/funcionario/novo-evento/01";
        }

        dto.setTipoEvento(tipo);

        common(model, dto, 2);
        return "funcionario/novo-evento-02-sobre-voce";
    }

    @PostMapping("/03")
    public String step02Post(@RequestParam(name = "modo_reporte", required = false) String modo,
                             @ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                             Principal principal) {

        Usuario usuario = getUsuarioLogado(principal);

        dto.setAnonimo("anonimo".equalsIgnoreCase(modo));
        dto.setModoReporte(dto.isAnonimo() ? "anonimo" : "sso");

        aplicarModoReporte(dto, usuario);

        return "redirect:/funcionario/novo-evento/03";
    }

    @GetMapping("/03")
    public String step03(@ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                         Principal principal,
                         Model model) {

        if (dto.getTipoEvento() == null || dto.getTipoEvento().isBlank()) {
            return "redirect:/funcionario/novo-evento/01";
        }

        Usuario usuario = getUsuarioLogado(principal);
        aplicarModoReporte(dto, usuario);

        common(model, dto, 3);
        model.addAttribute("areasDisponiveis", areaRepository.findByAtivoTrueOrderByNomeAsc());
        model.addAttribute("tiposImpactoDisponiveis", tipoImpactoRepository.findByAtivoTrueOrderByNomeAsc());
        return "funcionario/novo-evento-03-local-impactos";
    }

    @PostMapping("/04")
    public String step03Post(@RequestParam String area,
                             @RequestParam String departamentoLocal,
                             @RequestParam(required = false) String subarea,
                             @RequestParam(name = "impactos", required = false) List<String> impactos,
                             @ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                             Model model) {

        dto.setArea(area);
        dto.setDepartamentoLocal(departamentoLocal);
        dto.setSubarea(subarea);
        dto.setImpactos(impactos == null ? List.of() : impactos);
        dto.setPossuiDanoPatrimonial(possuiImpactoDanoPatrimonial(dto.getImpactos()));

        if (dto.getArea() == null || dto.getArea().isBlank()
                || dto.getDepartamentoLocal() == null || dto.getDepartamentoLocal().isBlank()
                || dto.getImpactos().isEmpty()) {
            common(model, dto, 3);
            model.addAttribute("areasDisponiveis", areaRepository.findByAtivoTrueOrderByNomeAsc());
            model.addAttribute("tiposImpactoDisponiveis", tipoImpactoRepository.findByAtivoTrueOrderByNomeAsc());
            model.addAttribute("erro", "Preencha Área/Departamento e selecione ao menos 1 impacto.");
            return "funcionario/novo-evento-03-local-impactos";
        }

        return "redirect:/funcionario/novo-evento/04";
    }

    @GetMapping("/04")
    public String step04(@ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto, Model model) {
        common(model, dto, 4);
        return "funcionario/novo-evento-04-detalhes";
    }

    @PostMapping("/05")
    public String step04Post(@RequestParam String titulo,
                             @RequestParam String descricao,
                             @RequestParam(required = false) String data_ocorrencia_custom,
                             @RequestParam(required = false) String hora_ocorrencia,
                             @RequestParam(required = false) String data_reporte_custom,
                             @RequestParam(required = false) String hora_reporte,
                             @ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                             Model model) {

        dto.setTitulo(titulo);
        dto.setDescricao(descricao);

        if (data_ocorrencia_custom != null && !data_ocorrencia_custom.isBlank()) {
            dto.setDataOcorrencia(LocalDate.parse(data_ocorrencia_custom));
        }
        if (hora_ocorrencia != null && !hora_ocorrencia.isBlank()) {
            dto.setHoraOcorrencia(LocalTime.parse(hora_ocorrencia));
        }

        if (data_reporte_custom != null && !data_reporte_custom.isBlank()) {
            dto.setDataReporte(LocalDate.parse(data_reporte_custom));
        }
        if (hora_reporte != null && !hora_reporte.isBlank()) {
            dto.setHoraReporte(LocalTime.parse(hora_reporte));
        }

        if (dto.getTitulo() == null || dto.getTitulo().isBlank()
                || dto.getDescricao() == null || dto.getDescricao().isBlank()) {
            common(model, dto, 4);
            model.addAttribute("erro", "Preencha título e descrição.");
            return "funcionario/novo-evento-04-detalhes";
        }

        return "redirect:/funcionario/novo-evento/05";
    }

    @GetMapping("/05")
    public String step05(@ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto, Model model) {
        common(model, dto, 5);
        model.addAttribute("regrasDisponiveis", regraSegurancaRepository.findByAtivoTrueOrderByNomeAsc());
        return "funcionario/novo-evento-05-regras-seguranca";
    }

    @PostMapping("/06")
    public String step05Post(@RequestParam(name = "regras", required = false) List<String> regras,
                             @ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                             Model model) {

        dto.setRegrasSeguranca(regras == null ? List.of() : regras);

        if (dto.getRegrasSeguranca().isEmpty()) {
            common(model, dto, 5);
            model.addAttribute("regrasDisponiveis", regraSegurancaRepository.findByAtivoTrueOrderByNomeAsc());
            model.addAttribute("erro", "Selecione ao menos 1 regra de segurança.");
            return "funcionario/novo-evento-05-regras-seguranca";
        }

        if (dto.isPossuiDanoPatrimonial()) return "redirect:/funcionario/novo-evento/06";
        return "redirect:/funcionario/novo-evento/07";
    }

    @GetMapping("/06")
    public String step06(@ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto, Model model) {
        if (!dto.isPossuiDanoPatrimonial()) return "redirect:/funcionario/novo-evento/07";
        common(model, dto, 6);
        return "funcionario/novo-evento-06-dano-patrimonial";
    }

    @PostMapping("/07")
    public String step06Post(@RequestParam(name = "tipo_dano", required = false) List<String> tiposDano,
                             @RequestParam(required = false) String dano_outro_descricao,
                             @ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto) {
        dto.setTiposDano(tiposDano == null ? List.of() : tiposDano);
        dto.setDanoOutroDescricao(dano_outro_descricao);
        return "redirect:/funcionario/novo-evento/07";
    }

    @GetMapping("/07")
    public String step07(@ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                         Principal principal,
                         Model model) {

        Usuario usuario = getUsuarioLogado(principal);
        aplicarModoReporte(dto, usuario);

        common(model, dto, 7);
        model.addAttribute("revisorTravado", usuario != null && usuario.getGestorVinculado() != null);
        return "funcionario/novo-evento-07-responsaveis";
    }

    @PostMapping("/08")
    public String step07Post(@RequestParam(required = false) String reportado_por,
                             @RequestParam(required = false) String revisor,
                             @RequestParam(required = false) String testemunha,
                             @ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                             Principal principal,
                             Model model) {

        Usuario usuario = getUsuarioLogado(principal);

        dto.setTestemunha(testemunha);

        if (dto.isAnonimo()) {
            dto.setReportadoPor("ANÔNIMO");
        } else {
            dto.setReportadoPor(reportado_por);
        }

        if (usuario != null && usuario.getGestorVinculado() != null) {
            dto.setRevisor(usuario.getGestorVinculado().getUsername());
        } else {
            dto.setRevisor(revisor);
        }

        boolean reportadoPorValido = dto.isAnonimo()
                || (dto.getReportadoPor() != null && !dto.getReportadoPor().isBlank());

        if (!reportadoPorValido
                || dto.getRevisor() == null || dto.getRevisor().isBlank()) {
            common(model, dto, 7);
            model.addAttribute("revisorTravado", usuario != null && usuario.getGestorVinculado() != null);
            model.addAttribute("erro", "Preencha os campos obrigatórios.");
            return "funcionario/novo-evento-07-responsaveis";
        }

        return "redirect:/funcionario/novo-evento/08";
    }

    @GetMapping("/08")
    public String step08(@ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto, Model model) {
        common(model, dto, 8);
        return "funcionario/novo-evento-08-documentacao";
    }

    @PostMapping("/09")
    public String step08Post(@RequestParam(name = "documentos", required = false) MultipartFile[] documentos,
                             @ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto) {

        if (documentos != null && documentos.length > 0) {
            List<String> anexos = (dto.getAnexos() == null) ? new ArrayList<>() : new ArrayList<>(dto.getAnexos());

            for (MultipartFile f : documentos) {
                if (f == null || f.isEmpty()) continue;
                try {
                    anexos.add(saveUpload(f));
                } catch (IOException e) {
                }
            }

            dto.setAnexos(anexos);
        }

        return "redirect:/funcionario/novo-evento/09";
    }

    @GetMapping("/09")
    public String step09(@ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                         Principal principal,
                         Model model) {

        if (dto.getTipoEvento() == null || dto.getTipoEvento().isBlank()) {
            return "redirect:/funcionario/novo-evento/01";
        }

        Usuario usuario = getUsuarioLogado(principal);
        aplicarModoReporte(dto, usuario);

        common(model, dto, 9);
        model.addAttribute("wizard", dto);
        return "funcionario/novo-evento-09-revisar-enviar";
    }

    @PostMapping("/finalizar")
    public String finalizar(@ModelAttribute("ocorrenciaWizard") OcorrenciaWizardDTO dto,
                            Principal principal,
                            SessionStatus sessionStatus) {

        if (dto.getTipoEvento() == null || dto.getTipoEvento().isBlank()) {
            return "redirect:/funcionario/novo-evento/01";
        }

        Usuario usuario = getUsuarioLogado(principal);
        aplicarModoReporte(dto, usuario);

        var salva = ocorrenciaService.criarOcorrencia(dto, usuario);
        sessionStatus.setComplete();

        return "redirect:/funcionario/sucesso?protocolo=" + salva.getProtocolo();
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

    private static final Path UPLOAD_DIR = Paths.get(System.getProperty("user.home"), "safelog_uploads");

    private static String cleanName(String name) {
        if (name == null) return "arquivo";
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private String saveUpload(MultipartFile file) throws IOException {
        Files.createDirectories(UPLOAD_DIR);

        String original = cleanName(file.getOriginalFilename());
        String stored = UUID.randomUUID().toString().substring(0, 8) + "_" + original;

        Path target = UPLOAD_DIR.resolve(stored);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        return stored + "|" + original;
    }
}

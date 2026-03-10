package com.safelog.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class OcorrenciaWizardDTO {

    @NotBlank(message = "Selecione o tipo do evento.")
    private String tipoEvento;

    @NotBlank(message = "Selecione como deseja reportar.")
    private String modoReporte;

    private boolean anonimo;

    private String nome;
    private String matricula;

    @Email(message = "E-mail inválido.")
    private String email;

    @NotBlank(message = "Informe a área.")
    private String area;

    private String subarea;

    @NotBlank(message = "Informe o departamento.")
    private String departamentoLocal;

    @NotEmpty(message = "Selecione ao menos um tipo de impacto.")
    private List<String> impactos = new ArrayList<>();

    @NotBlank(message = "Informe um título.")
    @Size(max = 200)
    private String titulo;

    @NotBlank(message = "Descreva o ocorrido.")
    @Size(min = 10, message = "Descreva com mais detalhes.")
    private String descricao;

    @NotNull(message = "Informe a data da ocorrência.")
    private LocalDate dataOcorrencia;

    private LocalTime horaOcorrencia;

    @NotNull(message = "Informe a data do reporte.")
    private LocalDate dataReporte;

    private LocalTime horaReporte;

    @NotEmpty(message = "Selecione ao menos uma regra de segurança.")
    private List<String> regrasSeguranca = new ArrayList<>();

    private boolean possuiDanoPatrimonial;

    private List<String> tiposDano = new ArrayList<>();

    private String danoOutroDescricao;

    private String reportadoPor;

    @NotBlank(message = "Informe o revisor/gestor responsável.")
    private String revisor;

    private String testemunha;

    private List<String> anexos = new ArrayList<>();

    private Long usuarioId;
    private String protocoloGerado;
}
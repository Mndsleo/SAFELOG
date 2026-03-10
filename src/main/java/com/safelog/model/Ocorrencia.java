package com.safelog.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ocorrencias")
public class Ocorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 30, nullable = false, updatable = false)
    private String protocolo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusOcorrencia status = StatusOcorrencia.NOVO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gestor_id")
    private Usuario gestorResponsavel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false, length = 30)
    private String tipoEvento;

    @Column(nullable = false, length = 20)
    private String modoReporte;

    @Column(nullable = false)
    private boolean anonimo;

    @Column(length = 120)
    private String nome;

    @Column(length = 50)
    private String matricula;

    @Column(length = 120)
    private String email;

    @Column(length = 120)
    private String unidade;

    @Column(nullable = false, length = 120)
    private String area;

    @Column(length = 120)
    private String subarea;

    @ElementCollection
    @CollectionTable(name = "ocorrencia_impactos", joinColumns = @JoinColumn(name = "ocorrencia_id"))
    @Column(name = "impacto", length = 50)
    private List<String> impactos = new ArrayList<>();

    @Column(nullable = false)
    private boolean possuiDanoPatrimonial;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, columnDefinition = "text")
    private String descricao;

    @Column(nullable = false)
    private LocalDate dataOcorrencia;

    private LocalTime horaOcorrencia;

    @Column(nullable = false)
    private LocalDate dataReporte;

    private LocalTime horaReporte;

    @ElementCollection
    @CollectionTable(name = "ocorrencia_regras", joinColumns = @JoinColumn(name = "ocorrencia_id"))
    @Column(name = "regra", length = 60)
    private List<String> regrasSeguranca = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "ocorrencia_tipos_dano", joinColumns = @JoinColumn(name = "ocorrencia_id"))
    @Column(name = "tipo_dano", length = 60)
    private List<String> tiposDano = new ArrayList<>();

    @Column(length = 500)
    private String danoOutroDescricao;

    @Column(length = 30)
    private String tipoPessoa;

    @Column(length = 120)
    private String reportadoPor;

    @Column(length = 120)
    private String departamento;

    @Column(length = 120)
    private String revisor;

    @Column(length = 120)
    private String testemunha;

    @ElementCollection
    @CollectionTable(name = "ocorrencia_anexos", joinColumns = @JoinColumn(name = "ocorrencia_id"))
    @Column(name = "anexo", length = 255)
    private List<String> anexos = new ArrayList<>();

    @Column(columnDefinition = "text")
    private String decisaoGestor;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime atualizadoEm;

    @PrePersist
    public void prePersist() {
        if (criadoEm == null) criadoEm = LocalDateTime.now();
        if (status == null) status = StatusOcorrencia.NOVO;
    }

    @PreUpdate
    public void preUpdate() {
        atualizadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public String getProtocolo() { return protocolo; }
    public void setProtocolo(String protocolo) { this.protocolo = protocolo; }

    public StatusOcorrencia getStatus() { return status; }
    public void setStatus(StatusOcorrencia status) { this.status = status; }

    public Usuario getGestorResponsavel() { return gestorResponsavel; }
    public void setGestorResponsavel(Usuario gestorResponsavel) { this.gestorResponsavel = gestorResponsavel; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

    public String getModoReporte() { return modoReporte; }
    public void setModoReporte(String modoReporte) { this.modoReporte = modoReporte; }

    public boolean isAnonimo() { return anonimo; }
    public void setAnonimo(boolean anonimo) { this.anonimo = anonimo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = unidade; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getSubarea() { return subarea; }
    public void setSubarea(String subarea) { this.subarea = subarea; }

    public List<String> getImpactos() { return impactos; }
    public void setImpactos(List<String> impactos) { this.impactos = impactos; }

    public boolean isPossuiDanoPatrimonial() { return possuiDanoPatrimonial; }
    public void setPossuiDanoPatrimonial(boolean possuiDanoPatrimonial) { this.possuiDanoPatrimonial = possuiDanoPatrimonial; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getDataOcorrencia() { return dataOcorrencia; }
    public void setDataOcorrencia(LocalDate dataOcorrencia) { this.dataOcorrencia = dataOcorrencia; }

    public LocalTime getHoraOcorrencia() { return horaOcorrencia; }
    public void setHoraOcorrencia(LocalTime horaOcorrencia) { this.horaOcorrencia = horaOcorrencia; }

    public LocalDate getDataReporte() { return dataReporte; }
    public void setDataReporte(LocalDate dataReporte) { this.dataReporte = dataReporte; }

    public LocalTime getHoraReporte() { return horaReporte; }
    public void setHoraReporte(LocalTime horaReporte) { this.horaReporte = horaReporte; }

    public List<String> getRegrasSeguranca() { return regrasSeguranca; }
    public void setRegrasSeguranca(List<String> regrasSeguranca) { this.regrasSeguranca = regrasSeguranca; }

    public List<String> getTiposDano() { return tiposDano; }
    public void setTiposDano(List<String> tiposDano) { this.tiposDano = tiposDano; }

    public String getDanoOutroDescricao() { return danoOutroDescricao; }
    public void setDanoOutroDescricao(String danoOutroDescricao) { this.danoOutroDescricao = danoOutroDescricao; }

    public String getTipoPessoa() { return tipoPessoa; }
    public void setTipoPessoa(String tipoPessoa) { this.tipoPessoa = tipoPessoa; }

    public String getReportadoPor() { return reportadoPor; }
    public void setReportadoPor(String reportadoPor) { this.reportadoPor = reportadoPor; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public String getRevisor() { return revisor; }
    public void setRevisor(String revisor) { this.revisor = revisor; }

    public String getTestemunha() { return testemunha; }
    public void setTestemunha(String testemunha) { this.testemunha = testemunha; }

    public List<String> getAnexos() { return anexos; }
    public void setAnexos(List<String> anexos) { this.anexos = anexos; }

    public String getDecisaoGestor() { return decisaoGestor; }
    public void setDecisaoGestor(String decisaoGestor) { this.decisaoGestor = decisaoGestor; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }

    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
}

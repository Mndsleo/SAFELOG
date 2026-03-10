package com.safelog.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "acoes_gestor")
public class AcaoGestor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoAcaoGestor tipo;

    @Column(columnDefinition = "text")
    private String comentario;

    @Column(nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ocorrencia_id")
    private Ocorrencia ocorrencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gestor_id")
    private Usuario gestor;

    public AcaoGestor() {}

    public AcaoGestor(TipoAcaoGestor tipo, String comentario, Ocorrencia ocorrencia, Usuario gestor) {
        this.tipo = tipo;
        this.comentario = comentario;
        this.ocorrencia = ocorrencia;
        this.gestor = gestor;
        this.criadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public TipoAcaoGestor getTipo() { return tipo; }
    public void setTipo(TipoAcaoGestor tipo) { this.tipo = tipo; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }

    public Ocorrencia getOcorrencia() { return ocorrencia; }
    public void setOcorrencia(Ocorrencia ocorrencia) { this.ocorrencia = ocorrencia; }

    public Usuario getGestor() { return gestor; }
    public void setGestor(Usuario gestor) { this.gestor = gestor; }
}

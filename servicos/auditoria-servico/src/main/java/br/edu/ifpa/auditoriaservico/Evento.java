package br.edu.ifpa.auditoriaservico;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/** Registro imutavel da trilha: nao ha setters nem operacao de alteracao/exclusao. */
@Entity
@Table(name = "evento_auditoria", indexes = @Index(name = "idx_evento_paciente", columnList = "pacienteId"))
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime quando;

    @Column(length = 60)
    private String usuario;

    @Column(length = 20)
    private String perfil;

    @Column(nullable = false, length = 40)
    private String acao;

    @Column(length = 40)
    private String recurso;

    private Long recursoId;

    private Long pacienteId;

    @Column(length = 300)
    private String detalhe;

    protected Evento() {
    }

    Evento(LocalDateTime quando, NovoEvento e) {
        this.quando = quando;
        this.usuario = limitar(e.usuario(), 60);
        this.perfil = limitar(e.perfil(), 20);
        this.acao = limitar(e.acao(), 40);
        this.recurso = limitar(e.recurso(), 40);
        this.recursoId = e.recursoId();
        this.pacienteId = e.pacienteId();
        this.detalhe = limitar(e.detalhe(), 300);
    }

    private static String limitar(String texto, int tamanho) {
        return texto == null || texto.length() <= tamanho ? texto : texto.substring(0, tamanho);
    }

    public Long getId() { return id; }
    public LocalDateTime getQuando() { return quando; }
    public String getUsuario() { return usuario; }
    public String getPerfil() { return perfil; }
    public String getAcao() { return acao; }
    public String getRecurso() { return recurso; }
    public Long getRecursoId() { return recursoId; }
    public Long getPacienteId() { return pacienteId; }
    public String getDetalhe() { return detalhe; }
}

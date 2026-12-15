package br.edu.ifpa.saudecerta.prontuario.adaptador.persistencia;

import java.time.LocalDateTime;

import br.edu.ifpa.saudecerta.prontuario.dominio.SolicitacaoDeExame;
import br.edu.ifpa.saudecerta.prontuario.dominio.StatusExame;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "solicitacao_exame")
public class SolicitacaoDeExameJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long atendimentoId;

    @Column(nullable = false, length = 200)
    private String tipoExame;

    @Column(nullable = false)
    private LocalDateTime solicitadoEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusExame status;

    protected SolicitacaoDeExameJpa() {
    }

    static SolicitacaoDeExameJpa de(SolicitacaoDeExame s) {
        SolicitacaoDeExameJpa jpa = new SolicitacaoDeExameJpa();
        jpa.id = s.getId();
        jpa.atendimentoId = s.getAtendimentoId();
        jpa.tipoExame = s.getTipoExame();
        jpa.solicitadoEm = s.getSolicitadoEm();
        jpa.status = s.getStatus();
        return jpa;
    }

    SolicitacaoDeExame paraDominio() {
        return SolicitacaoDeExame.reconstituir(id, atendimentoId, tipoExame, solicitadoEm, status);
    }
}

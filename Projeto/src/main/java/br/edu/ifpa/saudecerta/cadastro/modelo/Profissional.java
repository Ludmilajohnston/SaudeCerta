package br.edu.ifpa.saudecerta.cadastro.modelo;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import br.edu.ifpa.saudecerta.compartilhado.erro.RegraDeNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/** RF02: um profissional tem uma ou mais especialidades (N:N, ADR 0016). */
@Entity
@Table(name = "profissional")
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    /** Registro no conselho de classe (ex.: CRM-PA 12345). */
    @Column(nullable = false, unique = true, length = 30)
    private String registro;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "profissional_especialidade",
            joinColumns = @JoinColumn(name = "profissional_id"),
            inverseJoinColumns = @JoinColumn(name = "especialidade_id"))
    @OrderBy("nome")
    private Set<Especialidade> especialidades = new LinkedHashSet<>();

    @Column(nullable = false)
    private boolean ativo = true;

    protected Profissional() {
    }

    public Profissional(String nome, String registro, Especialidade... especialidades) {
        this(nome, registro, List.of(especialidades));
    }

    public Profissional(String nome, String registro, Collection<Especialidade> especialidades) {
        this.nome = nome;
        this.registro = registro;
        definirEspecialidades(especialidades);
    }

    public void atualizar(String nome, String registro, Collection<Especialidade> especialidades, boolean ativo) {
        this.nome = nome;
        this.registro = registro;
        definirEspecialidades(especialidades);
        this.ativo = ativo;
    }

    /** Regra do RF02: nao e possivel salvar sem ao menos uma especialidade. */
    private void definirEspecialidades(Collection<Especialidade> novas) {
        if (novas == null || novas.isEmpty()) {
            throw new RegraDeNegocioException("Informe ao menos uma especialidade.");
        }
        this.especialidades.clear();
        this.especialidades.addAll(novas);
    }

    /** Nomes separados por virgula (ex.: "Cardiologia, Clínica Geral"). */
    public String nomesDasEspecialidades() {
        return especialidades.stream().map(Especialidade::getNome).sorted().collect(Collectors.joining(", "));
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getRegistro() { return registro; }
    public List<Especialidade> getEspecialidades() { return List.copyOf(especialidades); }
    public boolean isAtivo() { return ativo; }
}

package mnemo.app.entities;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name="usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "login", nullable = false)
    private String login;

    @Column(name = "senha", nullable = false)
    private String senha;

    @OneToMany(mappedBy = "usuario")
    private List<Materia> materias;

    public Long getId() { return this.id; }

    public String getNome() { return this.nome; }

    public String getLogin() { return this.login; }

    public String getSenha() { return this.senha; }

    public List<Materia> getMaterias() { return this.materias; }

    public void setId(Long id) { this.id = id;}

    public void setNome(String nome) { this.nome = nome; }

    public void setLogin(String login) { this.login = login;}

    public void setSenha(String senha) { this.senha = senha; }

    public void setMaterias(List<Materia> materias) { this.materias = materias; }
}

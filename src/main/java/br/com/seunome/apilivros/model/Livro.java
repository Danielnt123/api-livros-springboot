package br.com.seunome.apilivros.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O campo 'titulo' é obrigatório")
    private String titulo;

    @NotBlank(message = "O campo 'autor' é obrigatório")
    private String autor;

    @NotNull(message = "O campo 'ano' é obrigatório")
    @Positive(message = "O campo 'ano' deve ser um número positivo")
    private Integer ano;

    @NotBlank(message = "O campo 'genero' é obrigatório")
    private String genero;

    public Livro() {
    }

    public Livro(String titulo, String autor, Integer ano, String genero) {
        this.titulo = titulo;
        this.autor = autor;
        this.ano = ano;
        this.genero = genero;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
}

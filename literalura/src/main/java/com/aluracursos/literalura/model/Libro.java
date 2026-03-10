package com.aluracursos.literalura.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String titulo;

    private String idioma;
    private Double descargas;

    @ManyToOne
    @JoinColumn(name = "autor_id")
    private Autor autor;

    // Constructor vacío requerido por JPA
    public Libro() {}

    // Constructor para convertir DatosLibro a Entidad
    public Libro(DatosLibro datosLibro, Autor autor) {
        this.titulo = datosLibro.titulo();
        this.idioma = !datosLibro.idiomas().isEmpty() ? datosLibro.idiomas().get(0) : "Desconocido";
        this.descargas = datosLibro.numeroDeDescargas();
        this.autor = autor;
    }

    // --- GETTERS Y SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }

    public Double getDescargas() { return descargas; }
    public void setDescargas(Double descargas) { this.descargas = descargas; }

    public Autor getAutor() { return autor; }
    public void setAutor(Autor autor) { this.autor = autor; }

    @Override
    public String toString() {
        // Validación para evitar NullPointerException si el autor no existe
        String nombreAutor = (this.autor != null) ? this.autor.getNombre() : "Autor no registrado";

        return String.format(
                "\n---------- LIBRO ----------\n" +
                        "Título: %s\n" +
                        "Autor: %s\n" +
                        "Idioma: %s\n" +
                        "Descargas: %.1f\n" +
                        "---------------------------",
                titulo, nombreAutor, idioma, descargas
        );
    }
}
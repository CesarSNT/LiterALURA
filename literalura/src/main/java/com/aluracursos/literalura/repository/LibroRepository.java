package com.aluracursos.literalura.repository;

import com.aluracursos.literalura.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Para evitar duplicados: buscar si el libro ya existe por título
    Optional<Libro> findByTituloIgnoreCase(String titulo);

    // Requisito: Listar libros por idioma
    List<Libro> findByIdioma(String idioma);
}
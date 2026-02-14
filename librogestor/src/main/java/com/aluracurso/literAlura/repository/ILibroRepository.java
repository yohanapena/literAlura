package com.aluracurso.literAlura.repository;

import com.aluracurso.literalura.model.Libro;
import com.aluracurso.literalura.model.Lenguaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ILibroRepository
        extends JpaRepository<Libro, Long> {

    // 🔥 Búsqueda ignorando mayúsculas/minúsculas
    Optional<Libro> findFirstByTituloContainingIgnoreCase(String titulo);


    List<Libro> findByLenguaje(Lenguaje lenguaje);

    List<Libro> findByAutoresNombre(String nombre);
}

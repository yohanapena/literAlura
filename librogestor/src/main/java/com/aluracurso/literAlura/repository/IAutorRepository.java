package com.aluracurso.literAlura.repository;

import com.aluracurso.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IAutorRepository
        extends JpaRepository<Autor, Long> {

    Optional<Autor> findByNombre(String nombre);
}


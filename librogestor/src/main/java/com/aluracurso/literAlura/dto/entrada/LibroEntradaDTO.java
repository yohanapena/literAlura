package com.aluracurso.literAlura.dto.entrada;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LibroEntradaDTO(
        @JsonAlias("title")
        String titulo,

        @JsonAlias("authors")
        List<AutorEntradaDTO> autores,

        @JsonAlias("languages")
        List<String> lenguaje,

        @JsonAlias("download_count")
        Integer numeroDeDescargas
) {
}

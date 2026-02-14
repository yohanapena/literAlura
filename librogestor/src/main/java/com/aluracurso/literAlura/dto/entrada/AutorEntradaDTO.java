package com.aluracurso.literAlura.dto.entrada;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AutorEntradaDTO(


        @JsonAlias("name")
        String nombre,

        @JsonAlias("birth_year")
        Integer fechaDeNacimiento,

        @JsonAlias("death_year")
        Integer fechaDeFallecimiento
) {
}

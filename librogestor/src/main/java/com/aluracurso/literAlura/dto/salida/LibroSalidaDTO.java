package com.aluracurso.literAlura.dto.salida;

import java.util.List;

public record LibroSalidaDTO(

        String titulo,
        String lenguaje,
        Integer numeroDeDescargas,
        List<AutorSalidaDTO> autores

) {

}

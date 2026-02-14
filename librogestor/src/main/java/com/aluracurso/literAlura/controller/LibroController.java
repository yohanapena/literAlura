package com.aluracurso.literalura.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.aluracurso.literalura.dto.salida.AutorSalidaDTO;
import com.aluracurso.literalura.dto.salida.LibroSalidaDTO;
import com.aluracurso.literalura.model.Autor;
import com.aluracurso.literalura.model.Lenguaje;
import com.aluracurso.literalura.model.Libro;
import com.aluracurso.literalura.repository.IAutorRepository;
import com.aluracurso.literalura.repository.ILibroRepository;
import com.aluracurso.literalura.service.ConsumoAPI;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private static final String URL_BASE = "https://gutendex.com/books/";
    private final ConsumoAPI consumoAPI = new ConsumoAPI();

    private final ILibroRepository libroRepo;
    private final IAutorRepository autorRepo;

    public LibroController(ILibroRepository libroRepo, IAutorRepository autorRepo) {
        this.libroRepo = libroRepo;
        this.autorRepo = autorRepo;
    }

    // ===========================
    // LISTAR TODOS
    // ===========================
    @GetMapping
    public List<LibroSalidaDTO> listar() {
        return libroRepo.findAll()
                .stream()
                .map(this::toSalida)
                .collect(Collectors.toList());
    }

    // ===========================
    // BUSCAR POR TÍTULO
    // ===========================
    @GetMapping("/titulo")
    public ResponseEntity<LibroSalidaDTO> porTitulo(@RequestParam String titulo) {


        Optional<Libro> libroEnBD =
                libroRepo.findFirstByTituloContainingIgnoreCase(titulo);

        if (libroEnBD.isPresent()) {
            return ResponseEntity.ok(toSalida(libroEnBD.get()));
        }


        String urlBusqueda = URL_BASE + "?search=" + titulo.replace(" ", "%20");
        String json = consumoAPI.obtenerDatos(urlBusqueda);
        ObjectMapper mapper = new ObjectMapper();

        try {
            JsonNode root = mapper.readTree(json);
            JsonNode results = root.path("results");

            if (results.isArray() && results.size() > 0) {

                JsonNode bookNode = results.get(0);
                String titleAPI = bookNode.path("title").asText(null);

                if (titleAPI == null) {
                    return ResponseEntity.notFound().build();
                }

                int descargas = bookNode.path("download_count").asInt(0);

                // Lenguaje
                Lenguaje lenguaje = null;
                JsonNode languages = bookNode.path("languages");
                if (languages.isArray() && languages.size() > 0) {
                    try {
                        lenguaje = Lenguaje.valueOf(
                                languages.get(0).asText().toUpperCase());
                    } catch (Exception e) {
                        lenguaje = null;
                    }
                }

                // Autores
                List<Autor> autores = new ArrayList<>();
                JsonNode authors = bookNode.path("authors");

                if (authors.isArray()) {
                    for (JsonNode a : authors) {
                        String nombre = a.path("name").asText(null);
                        Integer nacimiento = a.path("birth_year").isNull() ? null : a.path("birth_year").asInt();
                        Integer muerte = a.path("death_year").isNull() ? null : a.path("death_year").asInt();

                        if (nombre != null) {
                            Autor autorExistente = autorRepo.findByNombre(nombre)
                                    .orElseGet(() -> autorRepo.save(
                                            new Autor(nombre, nacimiento, muerte)));

                            autores.add(autorExistente);
                        }
                    }
                }

                Libro nuevoLibro = new Libro(titleAPI, autores, lenguaje, descargas);
                Libro guardado = libroRepo.save(nuevoLibro);

                return ResponseEntity.ok(toSalida(guardado));
            }

        } catch (Exception e) {
            throw new RuntimeException("Error al procesar JSON externo", e);
        }

        return ResponseEntity.notFound().build();
    }


    private LibroSalidaDTO toSalida(Libro lib) {

        List<AutorSalidaDTO> autores = lib.getAutores()
                .stream()
                .map(a -> new AutorSalidaDTO(
                        a.getNombre(),
                        a.getFechaDeNacimiento(),
                        a.getFechaDeFallecimiento()))
                .collect(Collectors.toList());

        return new LibroSalidaDTO(
                lib.getTitulo(),
                lib.getLenguaje() != null ? lib.getLenguaje().name() : null,
                lib.getDescargas(),
                autores);
    }
}

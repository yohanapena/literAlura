package com.aluracurso.literAlura.principal;

import com.aluracurso.literalura.model.Autor;
import com.aluracurso.literalura.model.Lenguaje;
import com.aluracurso.literalura.model.Libro;
import com.aluracurso.literalura.repository.IAutorRepository;
import com.aluracurso.literalura.repository.ILibroRepository;
import com.aluracurso.literalura.service.ConsumoAPI;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

@Component
public class Principal implements CommandLineRunner {

    private static final String URL_BASE = "https://gutendex.com/books/";
    private final ConsumoAPI consumoAPI = new ConsumoAPI();

    private final ILibroRepository libroRepo;
    private final IAutorRepository autorRepo;

    public Principal(ILibroRepository libroRepo, IAutorRepository autorRepo) {
        this.libroRepo = libroRepo;
        this.autorRepo = autorRepo;
    }

    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(System.in);
        boolean salir = false;

        while (!salir) {
            System.out.println("\nLiterAlura");
            System.out.println("1- Buscar libro por título");
            System.out.println("2- Listar libros registrados");
            System.out.println("3- Listar autores registrados");
            System.out.println("4- Listar autores vivos en un determinado año");
            System.out.println("5- Listar libros por idioma");
            System.out.println("6- Salir");
            System.out.print("Elegir opción: ");

            String opcion = scanner.nextLine().trim();

            switch (opcion) {
                case "1" -> buscarLibro(scanner);
                case "2" -> libroRepo.findAll().forEach(this::mostrar);
                case "3" -> autorRepo.findAll().forEach(a ->
                        System.out.println(a.getNombre()));
                case "4" -> {
                    System.out.print("Año: ");
                    int year = Integer.parseInt(scanner.nextLine());
                    autorRepo.findAll().stream()
                            .filter(a -> a.getFechaDeNacimiento() != null && a.getFechaDeNacimiento() <= year)
                            .filter(a -> a.getFechaDeFallecimiento() == null || a.getFechaDeFallecimiento() > year)
                            .forEach(a -> System.out.println(a.getNombre()));
                }
                case "5" -> {
                    System.out.print("Idioma (ES,EN,FR,PT): ");
                    String langCode = scanner.nextLine().toUpperCase();
                    try {
                        Lenguaje lang = Lenguaje.valueOf(langCode);
                        libroRepo.findByLenguaje(lang).forEach(this::mostrar);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Idioma desconocido");
                    }
                }
                case "6" -> salir = true;
                default -> System.out.println("Opción no válida");
            }
        }
    }

    private void buscarLibro(Scanner scanner) {

        System.out.print("Título: ");
        String titulo = scanner.nextLine().trim();

        Optional<Libro> libroEnBD =
                libroRepo.findFirstByTituloContainingIgnoreCase(titulo);

        if (libroEnBD.isPresent()) {
            System.out.println("\nLibro encontrado en base de datos:\n");
            mostrar(libroEnBD.get());
            return;
        }

        System.out.println("No está en BD. Buscando en API...");

        try {
            String urlBusqueda = URL_BASE + "?search=" + titulo.replace(" ", "%20");
            String json = consumoAPI.obtenerDatos(urlBusqueda);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);
            JsonNode results = root.path("results");

            if (results.isArray() && results.size() > 0) {

                JsonNode bookNode = results.get(0);

                String titleAPI = bookNode.path("title").asText(null);
                if (titleAPI == null) {
                    System.out.println("Libro sin título válido.");
                    return;
                }

                int descargas = bookNode.path("download_count").asInt(0);

                // Lenguaje
                Lenguaje lenguaje = null;
                JsonNode languages = bookNode.path("languages");
                if (languages.isArray() && languages.size() > 0) {
                    try {
                        lenguaje = Lenguaje.valueOf(
                                languages.get(0).asText().toUpperCase());
                    } catch (Exception ignored) {}
                }

                // Autores
                List<Autor> autores = new ArrayList<>();
                JsonNode authors = bookNode.path("authors");

                if (authors.isArray()) {
                    for (JsonNode a : authors) {
                        String nombre = a.path("name").asText(null);

                        if (nombre != null) {
                            nombre = nombre.trim();

                            Integer nacimiento = a.path("birth_year").isNull() ? null : a.path("birth_year").asInt();
                            Integer muerte = a.path("death_year").isNull() ? null : a.path("death_year").asInt();

                            String finalNombre = nombre;
                            Autor autorExistente = autorRepo.findByNombre(nombre)
                                    .orElseGet(() -> autorRepo.save(
                                            new Autor(finalNombre, nacimiento, muerte)));

                            autores.add(autorExistente);
                        }
                    }
                }

                Libro nuevoLibro = new Libro(titleAPI, autores, lenguaje, descargas);
                libroRepo.save(nuevoLibro);

                System.out.println("\nLibro importado desde API:\n");
                mostrar(nuevoLibro);

            } else {
                System.out.println("No encontrado en API.");
            }

        } catch (Exception e) {
            System.out.println("Error al consultar API: " + e.getMessage());
        }
    }

    private void mostrar(Libro l) {
        System.out.println("Título: " + l.getTitulo());
        String autores = l.getAutores().stream()
                .map(Autor::getNombre)
                .collect(Collectors.joining(", "));
        System.out.println("Autor(es): " + autores);
        System.out.println("Idioma: " + (l.getLenguaje() != null ? l.getLenguaje().name() : "N/A"));
        System.out.println("Número de descargas: " + l.getDescargas());
        System.out.println("--------");
    }
}

package com.aluracursos.literalura;

import com.aluracursos.literalura.model.*;
import com.aluracursos.literalura.repository.*;
import com.aluracursos.literalura.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;
import java.util.Scanner;

@SpringBootApplication
public class LiteraluraApplication implements CommandLineRunner {

	@Autowired
	private LibroRepository libroRepository;
	@Autowired
	private AutorRepository autorRepository;

	private Scanner lectura = new Scanner(System.in);
	private ConsumoAPI consumoApi = new ConsumoAPI();
	private ConvierteDatos conversor = new ConvierteDatos();
	private final String URL_BASE = "https://gutendex.com/books/?search=";

	public static void main(String[] args) {
		SpringApplication.run(LiteraluraApplication.class, args);
	}

	@Override
	public void run(String... args) {
		var opcion = -1;
		while (opcion != 0) {
			var menu = """
                    \n***************************************************
                    1 - Buscar libro por título (Web)
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    0 - Salir
                    ***************************************************
                    Elija la opción a través de su número:
                    """;
			System.out.println(menu);

			try {
				var entrada = lectura.nextLine();
				opcion = Integer.parseInt(entrada);
			} catch (NumberFormatException e) {
				System.out.println("Opción no válida. Por favor, ingrese un número.");
				continue;
			}

			switch (opcion) {
				case 1 -> buscarLibroWeb();
				case 2 -> mostrarLibros();
				case 3 -> mostrarAutores();
				case 4 -> autoresVivosPorAnio();
				case 5 -> filtrarPorIdioma();
				case 0 -> System.out.println("Cerrando la aplicación...");
				default -> System.out.println("Opción fuera de rango.");
			}
		}
	}

	private void buscarLibroWeb() {
		System.out.println("Ingrese el nombre del libro que desea buscar:");
		var nombreLibro = lectura.nextLine();
		var json = consumoApi.obtenerDatos(URL_BASE + nombreLibro.replace(" ", "%20"));
		var datosBusqueda = conversor.obtenerDatos(json, Datos.class);

		var libroEncontrado = datosBusqueda.resultados().stream()
				.filter(l -> l.titulo().toUpperCase().contains(nombreLibro.toUpperCase()))
				.findFirst();

		if (libroEncontrado.isPresent()) {
			DatosLibro datosLibro = libroEncontrado.get();

			// Evitar duplicados de Libros
			if (libroRepository.findByTituloIgnoreCase(datosLibro.titulo()).isPresent()) {
				System.out.println("El libro '" + datosLibro.titulo() + "' ya existe en la base de datos.");
				return;
			}

			// Manejo de Autor
			DatosAutor datosAutor = datosLibro.autor().get(0);
			Autor autor = autorRepository.findByNombreIgnoreCase(datosAutor.nombre())
					.orElseGet(() -> autorRepository.save(new Autor(datosAutor)));

			// Guardar Libro
			Libro libro = new Libro(datosLibro, autor);
			libroRepository.save(libro);
			System.out.println(libro);
		} else {
			System.out.println("Libro no encontrado en la API.");
		}
	}

	private void mostrarLibros() {
		List<Libro> libros = libroRepository.findAll();
		if (libros.isEmpty()) {
			System.out.println("No hay libros registrados.");
		} else {
			libros.forEach(System.out::println);
		}
	}

	private void mostrarAutores() {
		List<Autor> autores = autorRepository.findAll();
		if (autores.isEmpty()) {
			System.out.println("No hay autores registrados.");
		} else {
			autores.forEach(System.out::println);
		}
	}

	private void autoresVivosPorAnio() {
		System.out.println("Ingrese el año para buscar autores vivos:");
		try {
			var anio = Integer.parseInt(lectura.nextLine());
			List<Autor> autores = autorRepository.buscarAutoresVivosEnDeterminadoAño(anio);
			if (autores.isEmpty()) {
				System.out.println("No se encontraron autores vivos para el año " + anio);
			} else {
				autores.forEach(System.out::println);
			}
		} catch (NumberFormatException e) {
			System.out.println("Año no válido.");
		}
	}

	private void filtrarPorIdioma() {
		System.out.println("""
                Ingrese el código del idioma:
                es - Español
                en - Inglés
                fr - Francés
                pt - Portugués
                """);
		var idioma = lectura.nextLine();
		List<Libro> libros = libroRepository.findByIdioma(idioma);
		if (libros.isEmpty()) {
			System.out.println("No hay libros registrados en ese idioma.");
		} else {
			libros.forEach(System.out::println);
		}
	}
}
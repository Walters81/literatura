package com.alura.literatura.principal;

import com.alura.literatura.model.*;
import com.alura.literatura.repository.AutorRepository;
import com.alura.literatura.repository.LibroRepository;
import com.alura.literatura.service.ConsumoAPI;
import com.alura.literatura.service.ConvierteDatos;
import jakarta.transaction.Transactional;

import java.util.*;

public class Principal {
    private static final String URL_BASE = "https://gutendex.com/books/";
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private Scanner teclado = new Scanner(System.in);
    private LibroRepository repositorio;
    private AutorRepository repository;
    private Optional<Libro> libroBuscado;
    private Optional<Autor> autorBuscado;
    private List<Libro> libros;
    private List<Autor> autores;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository){
        this.repositorio = libroRepository;
        this.repository= autorRepository;
    }

    public void muestraElMenu(){
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    =============MENU DE LITERATURA================
                    1 - Buscar libro en la web
                    2 - Buscar Autores por su nombre
                    3 - Buscar libro por titulo
                    4 - Listar libros registrados
                    5 - Listar autores registrados
                    6 - Listar autores vivos en un determinado año
                    7 - Listar libros por idioma
                    
                    0 - Salir
                    ================================================
                    """;
            System.out.println(menu);
            System.out.println("Selecciona una opcion del menú: ");

            try{
                opcion = teclado.nextInt();
                teclado.nextLine(); // limpiar el buffer

                switch (opcion) {
                    case 1:
                        buscarLibroweb();
                        break;
                    case 2:
                        buscarAutores();
                        break;
                    case 3:
                        buscarLibroPorTitulo();
                        break;
                    case 4:
                        mostrarLibrosRegistrados();
                        break;
                    case 5:
                        mostrarAutoresRegistrados();
                        break;
                    case 6:
                        mostrarAutoresPorPeriodo();
                        break;
                    case 7:
                        mostrarLibrosPorIdioma();
                        break;
                    case 0:
                        System.out.println("Cerrando la aplicación...");
                        break;
                    default:
                        System.out.println("Opción inválida. Intenta con un número del menú");
            }
            } catch (InputMismatchException e){
                System.out.println("Entrada inválida. Por favor ingresa un número del menú");
                teclado.nextLine(); // limpiar el buffer para evitar bucle infinito
            }
        }
    }
    private DatosLibro getDatosLibro(){
        System.out.println("Escribe el nombre del libro que deseas buscar");
        var nombreLibro = teclado.nextLine();
        var json = consumoAPI.obtenerDatos(URL_BASE+"?search=" + nombreLibro.replace(" ","+"));
        System.out.println(json);
        Datos datosLibro = conversor.obtenerDatos(json, Datos.class);
        Optional<DatosLibro> libroBuscado = datosLibro.resultados().stream()
                .filter(l -> l.titulo().toUpperCase().contains(nombreLibro.toUpperCase()))
                .findFirst();
        if(libroBuscado.isPresent()){
            System.out.println("Libro Encontrado ");
            System.out.println(libroBuscado.get());
        }else {
            System.out.println("Libro no encontrado");
        }
        return libroBuscado.orElse(null);
    }
    @Transactional
    private void buscarLibroweb(){
        var datosLibro = getDatosLibro();
        if(datosLibro!= null && !datosLibro.autor().isEmpty()){
            String titulo = datosLibro.titulo();

            Optional<Libro> libroExistente = repositorio.findByTituloContainingIgnoreCase(titulo);
            if (libroExistente.isPresent()){
                System.out.println("El libro ya esta registrado: " + libroExistente.get().getTitulo());
                return;
            }
            // Solo el primer autor
            DatosAutor datosAutor = datosLibro.autor().get(0);
            Autor autor = repository.findByNombreContainingIgnoreCase(datosAutor.nombre())
                    .orElseGet(() ->{
                        Autor nuevoAutor = new Autor(datosAutor);
                        repository.save(nuevoAutor);
                        return nuevoAutor;
                    });
            Libro libro = new Libro(datosLibro, autor);
            repositorio.save(libro);
            System.out.println("Libro guardado: " + libro.getTitulo());
        }else {
            System.out.println("No se pudo guardar el libro porque no fue encontrado");
        }
    }
    private void buscarAutores(){
        System.out.println("Escriba el nombre del autor que desea buscar");
        var nombreAutor = teclado.nextLine();

        autorBuscado = repository.findByNombreContainingIgnoreCase(nombreAutor);

        if (autorBuscado.isPresent()){
            System.out.println("el autor buscado es: " + autorBuscado.get());
        }else {
            System.out.println("autor no encontrado");
        }
    }

    private void buscarLibroPorTitulo(){
        System.out.println("Escribe el nombre del libro que deseas buscar");
        var nombreLibro = teclado.nextLine();
        libroBuscado = repositorio.findByTituloContainingIgnoreCase(nombreLibro);

        if (libroBuscado.isPresent()){
            System.out.println("El libro buscado es: " + libroBuscado.get());
        }else {
            System.out.println("Libro no encontrado");
        }
    }

    private void mostrarLibrosRegistrados (){
        libros = repositorio.findAll();

        libros.stream()
                .sorted(Comparator.comparing(Libro::getTitulo))
                .forEach(libro -> {
                    System.out.println("Titulo: " + libro.getTitulo());
                    System.out.println("Autor: " + libro.getAutor().getNombre());
                    System.out.println("Idioma: " + libro.getIdioma());
                    System.out.println("Descargas: " + libro.getNumeroDeDescargas());
                    System.out.println("----------------------------------------");
                });

    }

    private void mostrarAutoresRegistrados(){
        autores = repository.findAll();

        autores.stream()
                .sorted(Comparator.comparing(Autor::getNombre))
                .forEach(autor -> {
                    System.out.println("Nombre: " + autor.getNombre());
                    System.out.println("Nacimiento: " + autor.getFechaDeNacimiento());
                    System.out.println("Muerte: " + autor.getFechaDeMuerte());
                    System.out.println("----------------------------------------");
                });


    }
    private void mostrarAutoresPorPeriodo(){
        System.out.println("Ingrese el año que desea consultar: ");
        int anio = teclado.nextInt();
        teclado.nextLine();

        List<Autor> autoresVivos = repository.findAll().stream()
                .filter(autor -> {
                    try {
                        int nacimiento = autor.getFechaDeNacimiento() != null ?
                                Integer.parseInt(autor.getFechaDeNacimiento().substring(0, 4)) : Integer.MIN_VALUE;
                        int muerte = autor.getFechaDeMuerte() != null ?
                                Integer.parseInt(autor.getFechaDeMuerte().substring(0, 4)) : Integer.MAX_VALUE;
                        return nacimiento <= anio && muerte >= anio;
                    } catch (Exception e){
                        return  false;
                    }
                })
                .toList();
        if (autoresVivos.isEmpty()){
            System.out.println("No se encontraron autores vivos en ese año.");
        } else {
            autoresVivos.forEach(autor -> {
                System.out.println("Nombre: " + autor.getNombre());
                System.out.println("Nacimiento: " + autor.getFechaDeNacimiento());
                System.out.println("Muerte: " + autor.getFechaDeMuerte());
                System.out.println("----------------------------------------");
            });
        }

    }
    private void mostrarLibrosPorIdioma(){
        System.out.println("Ingrese el idioma (Por ejemplo: 'en'. 'es', 'fr'):");
        String idioma = teclado.nextLine();

        List<Libro> librosPorIdioma = repositorio.findAll().stream()
                .filter(libro -> libro.getIdioma().contains(idioma))
                .toList();

        if (librosPorIdioma.isEmpty()){
            System.out.println("No se encontraron libros con ese idioma");
        } else {
            librosPorIdioma.forEach(libro -> {
                System.out.println("Titulo: " + libro.getTitulo());
                System.out.println("Autor: " + libro.getAutor().getNombre());
                System.out.println("Idioma: " + libro.getIdioma());
                System.out.println("----------------------------------------");
            });
        }

    }


}

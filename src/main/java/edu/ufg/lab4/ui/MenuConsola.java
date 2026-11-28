package edu.ufg.lab4.ui;

import edu.ufg.lab4.grafo.GrafoPonderado;
import edu.ufg.lab4.modelo.Edificio;
import edu.ufg.lab4.servicio.ResultadoRuta;
import edu.ufg.lab4.servicio.ServicioRutas;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Scanner;

/**
 * Interfaz de consola. No implementa algoritmos ni modifica directamente mapas.
 * Todas las acciones dentro de esta clase y sus datos se delegan a GrafoPonderado y ServicioRutas este es un modulo que solamente hace llamadas.
 */
public final class MenuConsola {

    private final GrafoPonderado grafo;
    private final ServicioRutas rutas;
    private final Scanner entrada;

    public MenuConsola() {
        this(new GrafoPonderado(), new Scanner(System.in));
    }

    public MenuConsola(GrafoPonderado grafo, Scanner entrada) {
        this.grafo = grafo;
        this.rutas = new ServicioRutas(grafo);
        this.entrada = entrada;
    }

    /** Mantiene el programa activo hasta elegir la opción de salida. */
    public void iniciar() {
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n========== CAMPUS - GRAFOS PONDERADOS ==========");
            System.out.println("1. Administración de edificios");
            System.out.println("2. Administración de caminos");
            System.out.println("3. Operaciones con distancias");
            System.out.println("4. Mostrar estructura del grafo");
            System.out.println("5. Salir");

            try {
                switch (leerOpcion()) {
                    case 1 -> menuEdificios();
                    case 2 -> menuCaminos();
                    case 3 -> menuOperaciones();
                    case 4 -> mostrarEstructura();
                    case 5 -> continuar = false;
                    default -> System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        System.out.println("Hasta pronto.");
    }

    private void menuEdificios() {
        while (true) {
            System.out.println("\n--- ADMINISTRACIÓN DE EDIFICIOS ---");
            System.out.println("1. Registrar edificio");
            System.out.println("2. Mostrar edificios");
            System.out.println("3. Buscar edificio");
            System.out.println("0. Volver al menú principal");
            try {
                switch (leerOpcion()) {
                    case 1 -> registrarEdificio();
                    case 2 -> mostrarEdificios();
                    case 3 -> buscarEdificio();
                    case 0 -> { return; }
                    default -> System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void menuCaminos() {
        while (true) {
            System.out.println("\n--- ADMINISTRACIÓN DE CAMINOS ---");
            System.out.println("1. Registrar camino");
            System.out.println("2. Consultar distancia directa");
            System.out.println("3. Mostrar todos los caminos");
            System.out.println("0. Volver al menú principal");
            try {
                switch (leerOpcion()) {
                    case 1 -> registrarCamino();
                    case 2 -> consultarDistanciaDirecta();
                    case 3 -> mostrarCaminos();
                    case 0 -> { return; }
                    default -> System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void menuOperaciones() {
        while (true) {
            System.out.println("\n--- OPERACIONES CON DISTANCIAS ---");
            System.out.println("1. Calcular distancia total de una ruta");
            System.out.println("2. Buscar ruta más corta (Dijkstra)");
            System.out.println("3. Mostrar conexión directa más larga");
            System.out.println("0. Volver al menú principal");
            try {
                switch (leerOpcion()) {
                    case 1 -> calcularRuta();
                    case 2 -> buscarRutaCorta();
                    case 3 -> conexionMasLarga();
                    case 0 -> { return; }
                    default -> System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void registrarEdificio() {
        String codigo = leerCodigo("Código (ej. E01): ");
        String nombre = leerTexto("Nombre del edificio: ");
        grafo.registrarEdificio(codigo, nombre);
        System.out.println("Edificio registrado correctamente.");
    }

    private void mostrarEdificios() {
        List<Edificio> edificios = new ArrayList<>(grafo.listarEdificios());
        edificios.sort(Comparator.comparing(Edificio::getCodigo));
        if (edificios.isEmpty()) {
            System.out.println("No hay edificios registrados.");
            return;
        }
        for (Edificio edificio : edificios) {
            System.out.println(edificio.getCodigo() + " - " + edificio.getNombre());
        }
    }

    private void buscarEdificio() {
        String codigo = leerCodigo("Código a buscar: ");
        System.out.println(grafo.existeEdificio(codigo)
            ? "El edificio " + codigo + " existe."
            : "El edificio " + codigo + " no existe.");
    }

    private void registrarCamino() {
        String origen = leerCodigo("Edificio de origen: ");
        String destino = leerCodigo("Edificio de destino: ");
        double metros = leerMetros();
        grafo.registrarCamino(origen, destino, metros);
        System.out.println("Camino registrado correctamente en ambos sentidos.");
    }

    private void consultarDistanciaDirecta() {
        String origen = leerCodigo("Origen: ");
        String destino = leerCodigo("Destino: ");
        if (!grafo.existeEdificio(origen) || !grafo.existeEdificio(destino)) {
            System.out.println("Uno o ambos edificios no existen.");
            return;
        }
        OptionalDouble metros = grafo.obtenerDistanciaDirecta(origen, destino);
        if (metros.isPresent()) {
            System.out.println("Existe camino directo: " + formatearMetros(metros.getAsDouble()));
        } else {
            System.out.println("No existe camino directo entre ambos edificios.");
        }
    }

    private void mostrarCaminos() {
        List<Edificio> edificios = new ArrayList<>(grafo.listarEdificios());
        edificios.sort(Comparator.comparing(Edificio::getCodigo));
        boolean hayCaminos = false;
        for (Edificio edificio : edificios) {
            String origen = edificio.getCodigo();
            // En un grafo no dirigido se evita imprimir E01-E02 y E02-E01.
            for (Map.Entry<String, Double> vecino : grafo.obtenerVecinos(origen).entrySet()) {
                if (origen.compareTo(vecino.getKey()) < 0) {
                    System.out.println(origen + " <-> " + vecino.getKey()
                        + " : " + formatearMetros(vecino.getValue()));
                    hayCaminos = true;
                }
            }
        }
        if (!hayCaminos) {
            System.out.println("No hay caminos registrados.");
        }
    }

    private void calcularRuta() {
        System.out.println("Escribe los edificios en orden, separados por comas.");
        System.out.println("Ejemplo: E01,E02,E04,E05");
        String linea = leerTexto("Ruta: ");
        String[] partes = linea.split(",", -1);
        List<String> codigos = new ArrayList<>();
        for (String parte : partes) {
            if (parte.isBlank()) {
                throw new IllegalArgumentException("La ruta contiene un código vacío");
            }
            codigos.add(parte.strip().toUpperCase(Locale.ROOT));
        }
        double total = rutas.calcularDistanciaRuta(codigos);
        mostrarDetalleRuta(codigos);
        System.out.println("DISTANCIA TOTAL: " + formatearMetros(total));
    }

    private void buscarRutaCorta() {
        String origen = leerCodigo("Origen: ");
        String destino = leerCodigo("Destino: ");
        Optional<ResultadoRuta> resultado = rutas.buscarRutaMasCorta(origen, destino);
        if (resultado.isEmpty()) {
            System.out.println("No existe una ruta entre los edificios seleccionados.");
            return;
        }
        System.out.println("RUTA MÁS CORTA (DIJKSTRA):");
        mostrarDetalleRuta(resultado.get().codigos());
        System.out.println("DISTANCIA MÍNIMA: "
            + formatearMetros(resultado.get().distanciaTotalMetros()));
    }

    private void conexionMasLarga() {
        String origen = leerCodigo("Edificio a consultar: ");
        rutas.obtenerConexionDirectaMasLarga(origen).ifPresentOrElse(
            conexion -> System.out.println("Conexión directa más larga: " + origen
                + " <-> " + conexion.getKey() + " : " + formatearMetros(conexion.getValue())),
            () -> System.out.println("El edificio no tiene conexiones directas.")
        );
    }

    private void mostrarEstructura() {
        List<Edificio> edificios = new ArrayList<>(grafo.listarEdificios());
        edificios.sort(Comparator.comparing(Edificio::getCodigo));
        if (edificios.isEmpty()) {
            System.out.println("El grafo está vacío.");
            return;
        }
        Map<String, String> nombres = new HashMap<>();
        for (Edificio edificio : edificios) {
            nombres.put(edificio.getCodigo(), edificio.getNombre());
        }
        for (Edificio edificio : edificios) {
            System.out.println("\n" + edificio.getCodigo() + " - " + edificio.getNombre() + ":");
            Map<String, Double> vecinos = grafo.obtenerVecinos(edificio.getCodigo());
            if (vecinos.isEmpty()) {
                System.out.println("  (Sin conexiones)");
            } else {
                vecinos.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(vecino -> System.out.println("  -> " + vecino.getKey()
                        + " - " + nombres.getOrDefault(vecino.getKey(), "Desconocido")
                        + " (" + formatearMetros(vecino.getValue()) + ")"));
            }
        }
    }

    private void mostrarDetalleRuta(List<String> codigos) {
        for (int i = 0; i < codigos.size(); i++) {
            System.out.println("  " + codigos.get(i));
            if (i < codigos.size() - 1) {
                String desde = codigos.get(i);
                String hasta = codigos.get(i + 1);
                double metros = grafo.obtenerDistanciaDirecta(desde, hasta)
                    .orElseThrow(() -> new IllegalStateException(
                        "Falta la conexión " + desde + " - " + hasta));
                System.out.println("    | " + formatearMetros(metros));
                System.out.println("    v");
            }
        }
    }

    private int leerOpcion() {
        System.out.print("Selecciona una opción: ");
        String texto = entrada.nextLine().strip();
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private String leerCodigo(String pregunta) {
        return leerTexto(pregunta).toUpperCase(Locale.ROOT);
    }

    private String leerTexto(String pregunta) {
        System.out.print(pregunta);
        String texto = entrada.nextLine().strip();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("El campo no puede estar vacío");
        }
        return texto;
    }

    private double leerMetros() {
        System.out.print("Distancia en metros: ");
        String texto = entrada.nextLine().strip().replace(',', '.');
        try {
            double metros = Double.parseDouble(texto);
            if (!Double.isFinite(metros) || metros <= 0) {
                throw new IllegalArgumentException("La distancia debe ser positiva y finita");
            }
            return metros;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("La distancia debe ser numérica");
        }
    }

    private String formatearMetros(double distancia) {
        if (distancia == Math.rint(distancia)) {
            return String.format(Locale.ROOT, "%.0f m", distancia);
        }
        return String.format(Locale.ROOT, "%.2f m", distancia);
    }
}

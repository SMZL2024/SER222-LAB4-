package edu.ufg.lab4.servicio;

import edu.ufg.lab4.grafo.GrafoPonderado;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;

/**
 * operaciones sobre distancias que no modifican la estructura del grafo
 * solo depende de existeEdificio(), obtenerVecinos() y
 * obtenerDistanciaDirecta() proporcionados por la clase GrafoPonderado.
 */
public final class ServicioRutas {

    private final GrafoPonderado grafo;

    public ServicioRutas(GrafoPonderado grafo) {
        this.grafo = Objects.requireNonNull(grafo, "El grafo es obligatorio");
    }

    /**
     * este metodo suma los pesos de la secuencia elegida por el usuario.
     * la secuencia debe tener al menos dos edificios consecutivos conectados.
     *
     * @throws IllegalArgumentException si un edificio o una arista no existe
     */
    public double calcularDistanciaRuta(List<String> ruta) {
        Objects.requireNonNull(ruta, "La ruta no puede ser nula");
        if (ruta.size() < 2) {
            throw new IllegalArgumentException("La ruta debe incluir al menos dos edificios");
        }

        List<String> codigos = new ArrayList<>();
        for (String codigo : ruta) {
            String normalizado = normalizarCodigo(codigo);
            validarEdificio(normalizado);
            codigos.add(normalizado);
        }

        double total = 0;
        for (int i = 0; i < codigos.size() - 1; i++) {
            String origen = codigos.get(i);
            String destino = codigos.get(i + 1);
            double metros = grafo.obtenerDistanciaDirecta(origen, destino)
                .orElseThrow(() -> new IllegalArgumentException(
                    "No existe un camino directo entre " + origen + " y " + destino));
            total += metros;
        }
        return total;
    }

    /**
     * lo que hace Dijkstra: busca la ruta de distancia mínima con pesos positivos
     * Una PriorityQueue permite priorizar el vértice con menor distancia en nuestro caso.
     *
     * @return Optional.empty() si los dos edificios existen pero no existe una conexión
     * @throws IllegalArgumentException si un edificio se encuentra registrado
     */
    public Optional<ResultadoRuta> buscarRutaMasCorta(String origen, String destino) {
        origen = normalizarCodigo(origen);
        destino = normalizarCodigo(destino);
        validarEdificio(origen);
        validarEdificio(destino);

        if (origen.equals(destino)) {
            return Optional.of(new ResultadoRuta(List.of(origen), 0));
        }

        Map<String, Double> distancias = new HashMap<>();
        Map<String, String> anteriores = new HashMap<>();
        PriorityQueue<NodoDistancia> pendientes = new PriorityQueue<>(
            Comparator.comparingDouble(NodoDistancia::distancia)
                      .thenComparing(NodoDistancia::codigo)
        );

        distancias.put(origen, 0.0);
        pendientes.offer(new NodoDistancia(origen, 0.0));

        while (!pendientes.isEmpty()) {
            NodoDistancia actual = pendientes.poll();

            // evita que una entrada anterior quede desactualizada.
            if (actual.distancia() > distancias.getOrDefault(
                    actual.codigo(), Double.POSITIVE_INFINITY)) {
                continue;
            }
            if (actual.codigo().equals(destino)) {
                break; // una vez encontramos la menor distancia al destino.
            }

            for (Map.Entry<String, Double> vecino :
                    grafo.obtenerVecinos(actual.codigo()).entrySet()) {
                String codigoVecino = vecino.getKey();
                double peso = vecino.getValue();
                double nuevaDistancia = actual.distancia() + peso;

                if (nuevaDistancia < distancias.getOrDefault(
                        codigoVecino, Double.POSITIVE_INFINITY)) {
                    distancias.put(codigoVecino, nuevaDistancia);
                    anteriores.put(codigoVecino, actual.codigo());
                    pendientes.offer(new NodoDistancia(codigoVecino, nuevaDistancia));
                }
            }
        }

        if (!distancias.containsKey(destino)) {
            return Optional.empty();
        }

        LinkedList<String> camino = new LinkedList<>();
        for (String paso = destino; paso != null; paso = anteriores.get(paso)) {
            camino.addFirst(paso);
        }
        return Optional.of(new ResultadoRuta(camino, distancias.get(destino)));
    }

    /**
     * Devuelve la arista DIRECTA de mayor peso que sale de un edificio x.
     * este no  busca el camino más largo del grafo (que es otro problema).
     */
    public Optional<Map.Entry<String, Double>> obtenerConexionDirectaMasLarga(String origen) {
        origen = normalizarCodigo(origen);
        validarEdificio(origen);
        return grafo.obtenerVecinos(origen).entrySet().stream()
            .sorted(Comparator.<Map.Entry<String, Double>>comparingDouble(Map.Entry::getValue)
                .reversed().thenComparing(Map.Entry::getKey))
            .findFirst()
            .map(e -> Map.entry(e.getKey(), e.getValue()));
    }

    private void validarEdificio(String codigo) {
        if (!grafo.existeEdificio(codigo)) {
            throw new IllegalArgumentException("El edificio " + codigo + " no existe");
        }
    }

    private String normalizarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del edificio es obligatorio");
        }
        return codigo.strip().toUpperCase(Locale.ROOT);
    }

    private record NodoDistancia(String codigo, double distancia) { }
}

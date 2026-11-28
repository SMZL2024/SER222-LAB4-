package edu.ufg.lab4.servicio;

import java.util.List;
import java.util.Objects;

/**
 * Resultado inmutable de Dijkstra: edificios recorridos y distancia total.
 * A partir de Java 17 se permite utilizar records para datos que no deben modificarse y se usan en el proyecto.
 *
 * @param codigos lista ordenada de edificios, incluido origen y destino
 * @param distanciaTotalMetros longitud de la ruta en metros
 */
public record ResultadoRuta(List<String> codigos, double distanciaTotalMetros) {

    public ResultadoRuta {
        Objects.requireNonNull(codigos, "La ruta no puede ser nula");
        codigos = List.copyOf(codigos); // Evita modificaciones desde otras clases.
        if (codigos.isEmpty()) {
            throw new IllegalArgumentException("La ruta no puede estar vacía");
        }
        if (!Double.isFinite(distanciaTotalMetros) || distanciaTotalMetros < 0) {
            throw new IllegalArgumentException("La distancia total debe ser finita y no negativa");
        }
    }
}

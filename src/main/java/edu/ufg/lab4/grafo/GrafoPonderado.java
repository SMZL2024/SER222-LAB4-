package edu.ufg.lab4.grafo;

import edu.ufg.lab4.modelo.Edificio;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.OptionalDouble;

public class GrafoPonderado {
    
    //permite buscar un edificio por su codigo
    private final Map<String, Edificio> edificios = new HashMap<>();
    
    //para cada edificio, guarda los codigos de sus vecinos y la distancia en metros
    private final Map<String, Map<String, Double>> adyacencias = new HashMap<>();
    
     /**
     * registra un edificio y prepara su lista de conexiones
     *
     * @throws IllegalArgumentException si falta un dato o el codigo ya existe
     */
    public void registrarEdificio(String codigo, String nombre) {
        String codigoNormalizado = normalizarCodigo(codigo);

        if (edificios.containsKey(codigoNormalizado)) {
            throw new IllegalArgumentException(
                    "Ya existe un edificio con el código " + codigoNormalizado + ".");
        }

        Edificio edificio = new Edificio(codigoNormalizado, nombre);
        edificios.put(codigoNormalizado, edificio);
        adyacencias.put(codigoNormalizado, new HashMap<>());
    }

    /** Consulta el código con el mismo formato usado en el registro. */
    public boolean existeEdificio(String codigo) {
        return edificios.containsKey(normalizarCodigo(codigo));
    }

    /** Devuelve los edificios registrados para que el menú pueda mostrarlos. */
    public List<Edificio> listarEdificios() {
        return List.copyOf(edificios.values());
    }

    /** Registra la misma distancia en ambos sentidos porque el grafo es no dirigido. */
    public void registrarCamino(String origen, String destino, double metros) {
        String desde = codigoRegistrado(origen);
        String hasta = codigoRegistrado(destino);
        if (desde.equals(hasta)) {
            throw new IllegalArgumentException("Un edificio no puede conectarse consigo mismo.");
        }
        if (!Double.isFinite(metros) || metros <= 0) {
            throw new IllegalArgumentException("La distancia debe ser positiva y finita.");
        }
        if (adyacencias.get(desde).containsKey(hasta)) {
            throw new IllegalArgumentException("Ya existe un camino entre " + desde + " y " + hasta + ".");
        }

        adyacencias.get(desde).put(hasta, metros);
        adyacencias.get(hasta).put(desde, metros);
    }

    /** Devuelve vecinos y distancias sin permitir modificaciones externas al grafo. */
    public Map<String, Double> obtenerVecinos(String codigo) {
        return Map.copyOf(adyacencias.get(codigoRegistrado(codigo)));
    }

    /** Devuelve un resultado vacío si los edificios existen pero no comparten un camino. */
    public OptionalDouble obtenerDistanciaDirecta(String origen, String destino) {
        String desde = codigoRegistrado(origen);
        String hasta = codigoRegistrado(destino);
        Double metros = adyacencias.get(desde).get(hasta);
        if (metros == null) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(metros);
    }

    private String codigoRegistrado(String codigo) {
        String normalizado = normalizarCodigo(codigo);
        if (!edificios.containsKey(normalizado)) {
            throw new IllegalArgumentException("El edificio " + normalizado + " no existe.");
        }
        return normalizado;
    }

    // usamos el mismo formato al registrar y al buscar un edificio
    private String normalizarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del edificio es obligatorio.");
        }

        return codigo.strip().toUpperCase(Locale.ROOT);
    }
}

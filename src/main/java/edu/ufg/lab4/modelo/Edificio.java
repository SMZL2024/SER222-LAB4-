package edu.ufg.lab4.modelo;

/**
 * representa un edificio del campus identificado por su codigo
 */
public class Edificio {

    private final String codigo;
    private final String nombre;

    /**
     * crea un edificio con los datos que se ingresaron en el menu
     *
     * @param codigo identificador del edificio
     * @param nombre nombre del edificio
     * @throws IllegalArgumentException si falta el codigo o el nombre
     */
    public Edificio(String codigo, String nombre) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del edificio es obligatorio.");
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del edificio es obligatorio.");
        }

        this.codigo = codigo.strip();
        this.nombre = nombre.strip();
    }

    /** Devuelve el codigo que identifica al edificio en el grafo */
    public String getCodigo() {
        return codigo;
    }

    /** Devuelve el nombre que se muestra en el menu */
    public String getNombre() {
        return nombre;
    }
}
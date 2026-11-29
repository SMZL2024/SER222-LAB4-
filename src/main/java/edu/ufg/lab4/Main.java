package edu.ufg.lab4;

import edu.ufg.lab4.ui.MenuConsola;

/**
 * Este es el punto de entrada al sistema, la logica esta dividida en los demas componentes
 * @author samuelmasferrer
 */
public class Main {
    /**
     * Evita instanciar una clase que solo inicia en el programa.
     * @param args 
     */

    public static void main(String[] args) {
        MenuConsola menu = new MenuConsola();
        menu.iniciar();
    }
}

package parchis.servidorpartida;

import parchis.dtos.ColorFicha;

/**
 * Datos fijos del tablero (la misma numeracion que usamos en la Unidad I):
 * 68 casillas en el recorrido, la salida de cada color y las casillas seguras
 * (las salidas y las de la estrella), donde no se puede comer.
 */
public class Tablero {

    public static final int CASILLAS = 68;

    private static final int[] SEGUROS = {3, 8, 13, 20, 25, 30, 37, 42, 47, 54, 59, 64};

    private Tablero() {
    }

    public static int salida(ColorFicha color) {
        switch (color) {
            case AMARILLO:
                return 13;
            case VERDE:
                return 30;
            case AZUL:
                return 47;
            default:
                return 64; // ROJO
        }
    }

    /** Pasa la posicion de una ficha (contada desde su salida) al numero de casilla del tablero. */
    public static int casillaDelTablero(ColorFicha color, int posicion) {
        return (salida(color) + posicion) % CASILLAS;
    }

    public static boolean esSeguro(int casilla) {
        for (int s : SEGUROS) {
            if (s == casilla) {
                return true;
            }
        }
        return false;
    }
}

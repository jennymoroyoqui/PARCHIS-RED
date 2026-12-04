package parchis.servidorpartida;

import parchis.dtos.PartidaDTO;

/**
 * Una ficha de un jugador. La posicion se cuenta desde su casilla de salida
 * (-1 en casa, 0 a 63 recorrido, 64 a 70 pasillo, 71 meta).
 */
public class Ficha {

    private final int numero;
    private int posicion = PartidaDTO.EN_CASA;

    public Ficha(int numero) {
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }

    public boolean estaEnCasa() {
        return posicion == PartidaDTO.EN_CASA;
    }

    public boolean estaEnMeta() {
        return posicion == PartidaDTO.META;
    }

    /** true si esta en las casillas que comparten todos los colores (donde se puede comer). */
    public boolean estaEnRecorrido() {
        return posicion >= 0 && posicion <= PartidaDTO.ULTIMA_DEL_RECORRIDO;
    }

    public void mandarACasa() {
        posicion = PartidaDTO.EN_CASA;
    }
}

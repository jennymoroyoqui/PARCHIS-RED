package parchis.servidorpartida;

import java.util.Random;

/** Dado normal de 6 caras. */
public class Dado {

    private final Random random = new Random();
    private int valor;

    public int generarValor() {
        valor = random.nextInt(6) + 1;
        return valor;
    }

    public int getValor() {
        return valor;
    }
}

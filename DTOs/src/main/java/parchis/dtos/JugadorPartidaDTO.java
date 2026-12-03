package parchis.dtos;

import java.io.Serializable;

/**
 * Un jugador dentro de la partida con la posicion de sus 4 fichas.
 * La posicion de cada ficha se cuenta desde su casilla de salida
 * (ver las constantes de PartidaDTO).
 */
public class JugadorPartidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String avatar;
    private final ColorFicha color;
    private final int[] fichas;
    private final boolean abandono;
    private final int fichasComidas;

    public JugadorPartidaDTO(String nombre, String avatar, ColorFicha color, int[] fichas,
            boolean abandono, int fichasComidas) {
        this.nombre = nombre;
        this.avatar = avatar;
        this.color = color;
        this.fichas = fichas.clone();
        this.abandono = abandono;
        this.fichasComidas = fichasComidas;
    }

    public String getNombre() {
        return nombre;
    }

    public String getAvatar() {
        return avatar;
    }

    public ColorFicha getColor() {
        return color;
    }

    /** Posicion de la ficha 1, 2, 3 o 4. */
    public int getPosicionFicha(int numero) {
        return fichas[numero - 1];
    }

    public boolean isAbandono() {
        return abandono;
    }

    public int getFichasComidas() {
        return fichasComidas;
    }

    public int getFichasEnMeta() {
        int total = 0;
        for (int posicion : fichas) {
            if (posicion == PartidaDTO.META) {
                total++;
            }
        }
        return total;
    }
}

package parchis.servidorpartida;

import parchis.dtos.ColorFicha;
import parchis.dtos.JugadorPartidaDTO;
import parchis.dtos.PartidaDTO;

/** Un jugador dentro de la partida, con sus 4 fichas. */
public class Jugador {

    private final String nombre;
    private final String avatar;
    private final ColorFicha color;
    private final Ficha[] fichas = new Ficha[PartidaDTO.FICHAS_POR_JUGADOR];
    private boolean abandono = false;
    private int fichasComidas = 0;

    public Jugador(String nombre, String avatar, ColorFicha color) {
        this.nombre = nombre;
        this.avatar = avatar;
        this.color = color;
        for (int i = 0; i < fichas.length; i++) {
            fichas[i] = new Ficha(i + 1);
        }
    }

    public String getNombre() {
        return nombre;
    }

    public ColorFicha getColor() {
        return color;
    }

    public Ficha[] getFichas() {
        return fichas;
    }

    /** numero va de 1 a 4. */
    public Ficha getFicha(int numero) {
        if (numero < 1 || numero > fichas.length) {
            return null;
        }
        return fichas[numero - 1];
    }

    public boolean isAbandono() {
        return abandono;
    }

    public void setAbandono(boolean abandono) {
        this.abandono = abandono;
    }

    public int getFichasComidas() {
        return fichasComidas;
    }

    public void sumarFichaComida() {
        fichasComidas++;
    }

    public int fichasEnMeta() {
        int total = 0;
        for (Ficha f : fichas) {
            if (f.estaEnMeta()) {
                total++;
            }
        }
        return total;
    }

    /** Cuanto ha avanzado en total; sirve para ordenar a los que no ganaron. */
    public int avance() {
        int total = 0;
        for (Ficha f : fichas) {
            if (!f.estaEnCasa()) {
                total += f.getPosicion() + 1;
            }
        }
        return total;
    }

    public JugadorPartidaDTO toDTO() {
        int[] posiciones = new int[fichas.length];
        for (int i = 0; i < fichas.length; i++) {
            posiciones[i] = fichas[i].getPosicion();
        }
        return new JugadorPartidaDTO(nombre, avatar, color, posiciones, abandono, fichasComidas);
    }
}

package parchis.presentacion;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import parchis.dtos.PartidaDTO;
import parchis.interfaces.partida.IFachadaPartida;
import parchis.interfaces.partida.IObservadorPartida;
import parchis.interfaces.partida.PartidaException;

/**
 * Controlador de la partida (CU-02 a CU-05). Las pantallas le avisan lo que
 * hace el jugador y el se lo pide a la fachada. Las reglas NO estan aqui:
 * el servidor dice que fichas se pueden mover y la pantalla solo las marca.
 */
public class ControlPartida implements IObservadorPartida {

    private final IFachadaPartida fachada;
    private final String nombreLocal;
    private final ControlSala controlSala;
    private PantallaPartida pantalla;
    private boolean salio = false;

    public ControlPartida(IFachadaPartida fachada, String nombreLocal, ControlSala controlSala) {
        this.fachada = fachada;
        this.nombreLocal = nombreLocal;
        this.controlSala = controlSala;
        fachada.agregarObservador(this);
    }

    /** CU-02: se une a la partida y muestra el tablero con las fichas en sus casas. */
    public void iniciar() {
        try {
            PartidaDTO partida = fachada.unirse(nombreLocal);
            pantalla = new PantallaPartida(this, nombreLocal);
            pantalla.mostrar(partida);
            pantalla.setVisible(true);
        } catch (PartidaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Parchís", JOptionPane.ERROR_MESSAGE);
            salirAlInicio();
        }
    }

    // CU-03

    public void lanzarDado() {
        try {
            fachada.lanzarDado(nombreLocal);
        } catch (PartidaException e) {
            pantalla.mostrarError(e.getMessage());
        }
    }

    public void moverFicha(int numeroFicha) {
        try {
            fachada.moverFicha(nombreLocal, numeroFicha);
        } catch (PartidaException e) {
            pantalla.mostrarError(e.getMessage());
        }
    }

    // CU-04

    /** Boton ABANDONAR (o cerrar la ventana con la X). */
    public void abandonar(boolean cerrarPrograma) {
        int opcion = JOptionPane.showConfirmDialog(pantalla,
                "¿Seguro que quieres abandonar la partida?\nTus fichas se quitan del tablero.",
                "Abandonar partida", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        salio = true;
        try {
            fachada.abandonar(nombreLocal);
        } catch (PartidaException e) {
            System.out.println("[ControlPartida] No se pudo avisar que abandono: " + e.getMessage());
        }
        if (cerrarPrograma) {
            fachada.desconectar();
            controlSala.cerrarAplicacion();
        } else {
            salirAlInicio();
        }
    }

    // CU-05

    public void jugarDeNuevo(PantallaGanador ganador) {
        ganador.dispose();
        controlSala.iniciar();
    }

    public void salir() {
        controlSala.cerrarAplicacion();
    }

    @Override
    public void partidaActualizada(PartidaDTO partida) {
        SwingUtilities.invokeLater(() -> {
            if (pantalla == null || salio) {
                return;
            }
            if (partida.isTerminada()) {
                mostrarGanador(partida);
            } else {
                pantalla.mostrar(partida);
            }
        });
    }

    @Override
    public void conexionPerdida(String motivo) {
        SwingUtilities.invokeLater(() -> {
            if (!salio) {
                JOptionPane.showMessageDialog(pantalla, "Se perdió la conexión con el servidor.\n" + motivo,
                        "Sin conexión", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void mostrarGanador(PartidaDTO partida) {
        salio = true;
        pantalla.dispose();
        pantalla = null;
        fachada.desconectar();
        controlSala.salirDeSala();   // asi la sala queda libre para otra partida
        new PantallaGanador(this, partida).setVisible(true);
    }

    private void salirAlInicio() {
        if (pantalla != null) {
            pantalla.dispose();
            pantalla = null;
        }
        fachada.desconectar();
        controlSala.salirDeSala();
        controlSala.iniciar();
    }
}

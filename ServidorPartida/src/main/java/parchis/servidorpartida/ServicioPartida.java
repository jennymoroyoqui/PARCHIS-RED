package parchis.servidorpartida;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import parchis.broker.ClienteBroker;
import parchis.broker.IReceptorMensajes;
import parchis.broker.Mensaje;
import parchis.broker.ServidorBroker;
import parchis.dtos.JugadorDTO;
import parchis.dtos.MovimientoDTO;
import parchis.dtos.ProtocoloPartida;
import parchis.dtos.ProtocoloSala;
import parchis.dtos.RespuestaPartidaDTO;
import parchis.dtos.SalaDTO;
import parchis.interfaces.partida.PartidaException;

/**
 * Recibe por el broker las peticiones de la partida y se las pasa a PartidaBO.
 *
 * Tambien escucha "sala.eventos": cuando la sala avisa que todos estan listos
 * se crea la partida (CU-02). Asi el ServidorSala no se tuvo que modificar.
 */
public class ServicioPartida implements IReceptorMensajes {

    private final ClienteBroker cliente;
    private final EstadisticasBO estadisticas;
    private final int fichasParaGanar;

    private PartidaBO partida;
    private boolean salaIniciada = false;
    private boolean estadisticasGuardadas = false;
    /** id del cliente en el broker -> nombre del jugador (para saber quien se desconecto) */
    private final Map<String, String> jugadorPorCliente = new HashMap<>();

    public ServicioPartida(ClienteBroker cliente, EstadisticasBO estadisticas, int fichasParaGanar) {
        this.cliente = cliente;
        this.estadisticas = estadisticas;
        this.fichasParaGanar = fichasParaGanar;
    }

    public void iniciar(String host, int puerto) throws IOException {
        cliente.setReceptor(this);
        cliente.conectar(host, puerto);
        cliente.suscribir(ProtocoloPartida.CANAL_PETICIONES);
        cliente.suscribir(ProtocoloSala.CANAL_EVENTOS);
        cliente.suscribir(ServidorBroker.CANAL_DESCONEXIONES);
    }

    @Override
    public synchronized void mensajeRecibido(Mensaje mensaje) {
        String tipo = mensaje.getTipo();
        if (ProtocoloSala.SALA_ACTUALIZADA.equals(tipo)) {
            salaActualizada((SalaDTO) mensaje.leerDatos());
        } else if (ServidorBroker.DESCONECTADO.equals(tipo)) {
            clienteDesconectado((String) mensaje.leerDatos());
        } else {
            atenderPeticion(mensaje);
        }
    }

    @Override
    public void conexionPerdida(String motivo) {
        System.out.println("[ServicioPartida] Se perdio la conexion con el broker: " + motivo);
        System.exit(1);
    }

    /** CU-02: la sala paso de "esperando" a "partida iniciada" -> se crea la partida. */
    private void salaActualizada(SalaDTO sala) {
        if (sala.isPartidaIniciada() && !salaIniciada) {
            partida = new PartidaBO(sala.getJugadores(), new Dado(), fichasParaGanar);
            jugadorPorCliente.clear();
            estadisticasGuardadas = false;
            log("Empieza una partida con " + sala.getNumeroJugadores() + " jugadores");
        } else if (partida != null && !partida.isTerminada()) {
            // Si alguien salio de la sala durante la partida, cuenta como que abandono
            for (Jugador j : partida.getJugadores()) {
                if (!j.isAbandono() && !estaEnSala(sala, j.getNombre())) {
                    abandonar(j.getNombre());
                }
            }
        }
        salaIniciada = sala.isPartidaIniciada();
    }

    private void atenderPeticion(Mensaje mensaje) {
        RespuestaPartidaDTO respuesta;
        try {
            if (partida == null) {
                throw new PartidaException("Todavía no ha empezado ninguna partida.");
            }
            switch (mensaje.getTipo()) {
                case ProtocoloPartida.UNIRSE -> {
                    String nombre = (String) mensaje.leerDatos();
                    if (!partida.tieneJugador(nombre)) {
                        throw new PartidaException("No estás en esta partida.");
                    }
                    jugadorPorCliente.put(mensaje.getRemitente(), nombre);
                }
                case ProtocoloPartida.LANZAR_DADO -> partida.lanzarDado((String) mensaje.leerDatos());
                case ProtocoloPartida.MOVER_FICHA -> {
                    MovimientoDTO mov = (MovimientoDTO) mensaje.leerDatos();
                    partida.moverFicha(mov.getNombreJugador(), mov.getNumeroFicha());
                }
                case ProtocoloPartida.ABANDONAR -> partida.abandonar((String) mensaje.leerDatos());
                default -> {
                    log("Peticion desconocida: " + mensaje);
                    return;
                }
            }
            respuesta = RespuestaPartidaDTO.exito(partida.crearDTO());
        } catch (PartidaException e) {
            respuesta = RespuestaPartidaDTO.error(e.getMessage());
            log("Rechazado (" + mensaje.getTipo() + "): " + e.getMessage());
        }

        publicar(ProtocoloPartida.PREFIJO_CANAL_CLIENTE + mensaje.getRemitente(), ProtocoloPartida.RESPUESTA, respuesta);
        if (respuesta.isExito() && !ProtocoloPartida.UNIRSE.equals(mensaje.getTipo())) {
            log(partida.crearDTO().getMensaje());
            publicarPartida();
        }
    }

    /** CU-04: el jugador cerro el programa sin presionar Abandonar. */
    private void clienteDesconectado(String idCliente) {
        String nombre = jugadorPorCliente.remove(idCliente);
        if (nombre != null && partida != null && !partida.isTerminada()) {
            log(nombre + " se desconecto");
            abandonar(nombre);
        }
    }

    private void abandonar(String nombre) {
        try {
            partida.abandonar(nombre);
            log(nombre + " abandono la partida");
            publicarPartida();
        } catch (PartidaException e) {
            log("No se pudo sacar a " + nombre + ": " + e.getMessage());
        }
    }

    private void publicarPartida() {
        // CU-05: cuando termina se guardan las estadisticas una sola vez
        if (partida.isTerminada() && !estadisticasGuardadas) {
            estadisticasGuardadas = true;
            log("Termino la partida, gano " + partida.getGanador());
            estadisticas.registrarPartida(partida);
        }
        publicar(ProtocoloPartida.CANAL_EVENTOS, ProtocoloPartida.PARTIDA_ACTUALIZADA, partida.crearDTO());
    }

    private boolean estaEnSala(SalaDTO sala, String nombre) {
        for (JugadorDTO j : sala.getJugadores()) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    private void publicar(String canal, String tipo, Serializable datos) {
        try {
            cliente.publicar(canal, tipo, datos);
        } catch (IOException e) {
            log("No se pudo publicar en " + canal + ": " + e.getMessage());
        }
    }

    private static void log(String texto) {
        System.out.println("[ServicioPartida] " + texto);
    }
}

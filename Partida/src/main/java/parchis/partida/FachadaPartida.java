package parchis.partida;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import parchis.broker.ClienteBroker;
import parchis.broker.IReceptorMensajes;
import parchis.broker.Mensaje;
import parchis.dtos.MovimientoDTO;
import parchis.dtos.PartidaDTO;
import parchis.dtos.ProtocoloPartida;
import parchis.dtos.RespuestaPartidaDTO;
import parchis.interfaces.partida.IFachadaPartida;
import parchis.interfaces.partida.IObservadorPartida;
import parchis.interfaces.partida.PartidaException;

/**
 * Fachada de la partida. Funciona igual que FachadaSala: publica la peticion
 * en "partida.peticiones", espera la respuesta en su canal "cliente.id" y
 * escucha "partida.eventos" para avisar cuando otro jugador hace algo.
 */
public class FachadaPartida implements IFachadaPartida, IReceptorMensajes {

    private static final int SEGUNDOS_ESPERA = 5;

    private final String host;
    private final int puerto;
    private final ClienteBroker cliente = new ClienteBroker();
    private final List<IObservadorPartida> observadores = new CopyOnWriteArrayList<>();
    private final BlockingQueue<RespuestaPartidaDTO> respuestas = new LinkedBlockingQueue<>();
    private boolean conectado = false;

    public FachadaPartida(String host, int puerto) {
        this.host = host;
        this.puerto = puerto;
        cliente.setReceptor(this);
    }

    @Override
    public PartidaDTO unirse(String nombreJugador) throws PartidaException {
        return enviar(ProtocoloPartida.UNIRSE, nombreJugador).getPartida();
    }

    @Override
    public void lanzarDado(String nombreJugador) throws PartidaException {
        enviar(ProtocoloPartida.LANZAR_DADO, nombreJugador);
    }

    @Override
    public void moverFicha(String nombreJugador, int numeroFicha) throws PartidaException {
        enviar(ProtocoloPartida.MOVER_FICHA, new MovimientoDTO(nombreJugador, numeroFicha));
    }

    @Override
    public void abandonar(String nombreJugador) throws PartidaException {
        enviar(ProtocoloPartida.ABANDONAR, nombreJugador);
    }

    @Override
    public void agregarObservador(IObservadorPartida observador) {
        observadores.add(observador);
    }

    @Override
    public void desconectar() {
        conectado = false;
        cliente.cerrar();
    }

    @Override
    public void mensajeRecibido(Mensaje mensaje) {
        if (ProtocoloPartida.RESPUESTA.equals(mensaje.getTipo())) {
            respuestas.offer((RespuestaPartidaDTO) mensaje.leerDatos());
        } else if (ProtocoloPartida.PARTIDA_ACTUALIZADA.equals(mensaje.getTipo())) {
            PartidaDTO partida = (PartidaDTO) mensaje.leerDatos();
            for (IObservadorPartida o : observadores) {
                o.partidaActualizada(partida);
            }
        }
    }

    @Override
    public void conexionPerdida(String motivo) {
        conectado = false;
        for (IObservadorPartida o : observadores) {
            o.conexionPerdida(motivo);
        }
    }

    private synchronized RespuestaPartidaDTO enviar(String tipo, Serializable datos) throws PartidaException {
        conectar();
        respuestas.clear();
        try {
            cliente.publicar(ProtocoloPartida.CANAL_PETICIONES, tipo, datos);
            RespuestaPartidaDTO respuesta = respuestas.poll(SEGUNDOS_ESPERA, TimeUnit.SECONDS);
            if (respuesta == null) {
                throw new PartidaException("El servidor de la partida no respondió. ¿Está corriendo ServidorPartida?");
            }
            if (!respuesta.isExito()) {
                throw new PartidaException(respuesta.getError());
            }
            return respuesta;
        } catch (IOException e) {
            conectado = false;
            throw new PartidaException("Se perdió la conexión con el broker.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PartidaException("Se interrumpió la espera de la respuesta.");
        }
    }

    private void conectar() throws PartidaException {
        if (conectado) {
            return;
        }
        try {
            cliente.conectar(host, puerto);
            cliente.suscribir(ProtocoloPartida.CANAL_EVENTOS);
            cliente.suscribir(ProtocoloPartida.PREFIJO_CANAL_CLIENTE + cliente.getId());
            conectado = true;
        } catch (IOException e) {
            throw new PartidaException("No se pudo conectar con el broker en " + host + ":" + puerto + ".");
        }
    }
}

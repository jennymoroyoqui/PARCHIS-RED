package parchis.servidorpartida;

import java.io.IOException;
import parchis.broker.ClienteBroker;
import parchis.broker.ServidorBroker;

/**
 * Arranca el ServidorPartida. Se corre en la computadora 1 despues de MainBroker
 * (puede ser antes o despues de MainServidorSala).
 * Argumentos opcionales: [ipBroker] [puerto] [fichasParaGanar]
 * El tercero es para pruebas: con 1 la partida termina cuando alguien mete una ficha.
 */
public class MainServidorPartida {

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int puerto = args.length > 1 ? Integer.parseInt(args[1]) : ServidorBroker.PUERTO_POR_DEFECTO;
        int fichasParaGanar = args.length > 2 ? Integer.parseInt(args[2]) : 4;

        ServicioPartida servicio = new ServicioPartida(new ClienteBroker(), new EstadisticasBO(), fichasParaGanar);
        try {
            servicio.iniciar(host, puerto);
            System.out.println("[ServidorPartida] Conectado al broker en " + host + ":" + puerto
                    + ". Esperando a que empiece una partida...");
        } catch (IOException e) {
            System.out.println("[ServidorPartida] No se pudo conectar al broker en " + host + ":" + puerto
                    + ". Primero corre MainBroker.");
            System.exit(1);
        }
    }
}

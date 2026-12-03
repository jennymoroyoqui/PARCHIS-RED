package parchis.interfaces.partida;

import parchis.dtos.PartidaDTO;

/** Lo implementa ControlPartida para enterarse de lo que hacen los demas jugadores. */
public interface IObservadorPartida {

    void partidaActualizada(PartidaDTO partida);

    void conexionPerdida(String motivo);
}

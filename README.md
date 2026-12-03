Parchís en red

Arquitectura de Software - Equipo 5

Integrantes: Ricardo Félix Valenzuela (CU-01 y CU-02), Jenny Alejandra Moroyoqui Molina (CU-03) y Juan Diego Peña Valenzuela (CU-04 y CU-05).

Juego de parchís para 2 a 4 jugadores, cada uno en su computadora. Usa el estilo **Message Broker**: nadie habla directo con nadie, todos le mandan mensajes al broker y el broker se los reenvía a quien esté suscrito. Los perfiles y las estadísticas se guardan en MySQL.

| CU | Nombre | Qué hace |
|---|---|---|
| CU-01 | Registrarse y unirse a la sala | Crear el perfil (nombre, avatar y color), entrar a la sala de espera y presionar ESTOY LISTO |
| CU-02 | Iniciar partida | Cuando todos están listos (mínimo 2) se crea la partida y todos ven el tablero |
| CU-03 | Lanzar dado y mover ficha | El jugador en turno tira los dos dados y elige qué ficha mover |
| CU-04 | Abandonar partida | El jugador sale (o se cae su conexión) y los demás siguen jugando |
| CU-05 | Terminar partida y registrar estadísticas | Pantalla del ganador y se guardan las estadísticas en MySQL |

---

## 1. La idea en un dibujo

```
  Computadora 2                          Computadora 1
 ┌──────────────┐        ┌──────────────────────────────────────────┐
 │ Presentacion │        │  Presentacion (otro jugador)             │
 │ ControlSala  │        │                                          │
 │ ControlPartida        │            ┌──────────┐                  │
 │ FachadaSala ─┼──┐     │            │  BROKER  │◀── fachadas del  │
 │ FachadaPartida  └─────┼───────────▶│          │    jugador 1     │
 └──────────────┘        │            └────┬─────┘                  │
                         │        ┌────────┴────────┐               │
                         │   ServidorSala     ServidorPartida       │
                         │        └────── MySQL ────┘               │
                         └──────────────────────────────────────────┘
```

* El **ServidorSala** tiene la sala "oficial" (nombres, colores, quién está listo) y guarda los perfiles.
* El **ServidorPartida** tiene la partida "oficial" y las reglas (`PartidaBO`). Cuando la sala avisa que todos están listos crea la partida, y al final guarda las estadísticas.
* Cada computadora solo necesita saber **la IP del broker** (`parchis.properties`).

Canales del broker:

```
sala.peticiones      jugadores ──▶ ServidorSala       (ENTRAR, LISTO, SALIR)
sala.eventos         ServidorSala ──▶ todos           (SALA_ACTUALIZADA)
partida.peticiones   jugadores ──▶ ServidorPartida    (UNIRSE, LANZAR_DADO, MOVER_FICHA, ABANDONAR)
partida.eventos      ServidorPartida ──▶ todos        (PARTIDA_ACTUALIZADA)
cliente.<id>         un servidor ──▶ un jugador       (RESPUESTA: ok o error)
broker.desconexiones broker ──▶ servidores            (DESCONECTADO)
```

## 2. Módulos (= componentes del diagrama)

| Módulo | Capa | Qué tiene |
|---|---|---|
| `DTOs` | Negocio (DTO) | Sala: `PerfilDTO`, `JugadorDTO`, `SalaDTO`, `RespuestaDTO`, `ColorFicha`, `ProtocoloSala`. Partida: `PartidaDTO`, `JugadorPartidaDTO`, `MovimientoDTO`, `RespuestaPartidaDTO`, `ProtocoloPartida` |
| `InterfacesSala` | Negocio (interfaces) | `IFachadaSala`, `IObservadorSala`, `SalaException` |
| `InterfacesPartida` | Negocio (interfaces) | `IFachadaPartida`, `IObservadorPartida`, `PartidaException` |
| `SalaMock` | Negocio (mock) | `FachadaSalaMock`: la sala en memoria, sin red |
| `Sala` | Negocio (subsistema) | `FachadaSala`: habla con el ServidorSala por el broker |
| `Partida` | Negocio (subsistema) | `FachadaPartida`: habla con el ServidorPartida por el broker |
| `Fabrica` | — | `FabricaFachadas`: el **único** que conoce las fachadas concretas |
| `Presentacion` | Presentación | Pantallas Swing, `ControlSala`, `ControlPartida`, `MainCliente` |
| `Broker` | Infraestructura | `ServidorBroker`, `ClienteBroker`, `Mensaje` y el prototipo |
| `ServidorSala` | Negocio (servidor) | `ServicioSala`, `SalaBO`, `PerfilBO`, `MainServidorSala` |
| `ServidorPartida` | Negocio (servidor) | `ServicioPartida`, `PartidaBO` (reglas), `Jugador`, `Ficha`, `Dado`, `Tablero`, `EstadisticasBO`, `MainServidorPartida` |
| `Persistencia` | Datos | DAOs de perfiles, estadísticas y partidas (todo el SQL), `FabricaDAO`, `ConexionBD` |

Las pantallas solo conocen `IFachadaSala` e `IFachadaPartida`; el módulo `Presentacion` no depende del `Broker`. Más detalle en [docs/02-diseno.md](docs/02-diseno.md) (sala) y [docs/03-partida.md](docs/03-partida.md) (partida).

## 3. Cómo abrirlo

1. NetBeans → **File → Open Project** → la carpeta del repositorio.
2. Clic derecho al proyecto **Parchis en red** → **Clean and Build**. Debe decir `BUILD SUCCESS` (también corre las pruebas de `PartidaBOTest`).
3. Cada módulo deja su .jar en `target/`: `Broker/target/Broker.jar`, `ServidorSala/target/ServidorSala.jar`, `ServidorPartida/target/ServidorPartida.jar` y `Presentacion/target/Presentacion.jar`.

Necesitan JDK 17 o más nuevo. MySQL solo hace falta en la computadora 1.

## 4. Cómo correrlo

Son **4 programas**: **Broker**, **ServidorSala**, **ServidorPartida** y **Presentacion** (uno por jugador). El orden siempre es Broker → ServidorSala → ServidorPartida → Presentacion.

Desde NetBeans: en **Parchis en red → Modules**, doble clic al módulo (se abre como proyecto) → clic derecho → **Run**. Con los .jar: `java -jar Broker.jar`, etc.

### a) MySQL (una vez, en la computadora 1)

1. En MySQL Workbench correr `Persistencia/sql/parchis.sql` (crea las tablas `perfiles`, `estadisticas` y `partidas`).
2. Copiar `bd.properties.ejemplo` como `bd.properties` en `ServidorSala/` y en `ServidorPartida/` (o junto a los .jar) y escribir la contraseña. **Ese archivo no se sube a GitHub.**

Sin MySQL el juego funciona igual, pero los servidores muestran `ERROR de base de datos` y no se guarda nada.

### b) En red en UNA sola computadora (2 a 4 jugadores)

1. `Presentacion/parchis.properties` debe decir `broker.host=localhost` (así viene en GitHub).
2. Run **Broker** → esperar `Broker escuchando en el puerto 5000`.
3. Run **ServidorSala** → esperar `Esperando jugadores...`.
4. Run **ServidorPartida** → esperar `Esperando a que empiece una partida...`.
5. Run **Presentacion** una vez por jugador (cada Run abre otra ventana).
6. En cada ventana: nombre, avatar y un color **distinto** → CONTINUAR → ESTOY LISTO.
7. Cuando todos están listos empieza la cuenta regresiva y se abre el tablero. El jugador en turno presiona LANZAR DADOS y da clic en una ficha marcada.

### c) En varias computadoras

**Computadora 1:** MySQL, Broker, ServidorSala, ServidorPartida y (si quieren) un jugador. El Broker imprime las IPs de la computadora; anoten la de la red WiFi. Si Windows pregunta por el firewall → **Permitir acceso** a Java en redes privadas.

**Las demás:** solo `Presentacion.jar` y `parchis.properties`, con `broker.host=` la IP de la computadora 1. Ese cambio no se sube a GitHub. Todas en la **misma red**.

### d) Con el mock (sin red, solo la sala)

En `Fabrica/.../FabricaFachadas.java` poner `USAR_MOCK = true` y correr solo **Presentacion**. El mock ya tiene a **Sofia (rojo, lista)**: sirve para probar los flujos alternos del CU-01. La partida siempre es en red.

### e) Opciones

* **Otro puerto** (en algunas Windows el 5000 ya está ocupado): `java -jar Broker.jar 6060`, `java -jar ServidorSala.jar localhost 6060`, `java -jar ServidorPartida.jar localhost 6060` y en `parchis.properties`: `broker.puerto=6060`.
* **Partida corta** (gana el que mete 1 ficha): `java -jar ServidorPartida.jar localhost 5000 1`.
* **Servidor en otra computadora:** el primer parámetro es la IP del broker.

### f) Si algo falla

| Lo que sale | Por qué | Qué hacer |
|---|---|---|
| `No se pudo conectar con el broker` | El Broker no está corriendo o la IP está mal | Correr primero **Broker**; revisar `parchis.properties` |
| El Broker se cierra con `BindException` | Otro programa ya usa el puerto 5000 | Usar otro puerto (opción e) |
| `El servidor de la sala no respondió` | ServidorSala no está corriendo | Correr **ServidorSala** |
| `El servidor de la partida no respondió` | ServidorPartida no está corriendo | Correr **ServidorPartida** y volver a entrar |
| `ERROR de base de datos` | No hay MySQL, no se corrió el script o la contraseña está mal | Revisar la opción a). El juego sigue funcionando |
| Otra computadora no conecta | IP equivocada, otra red o el firewall | Misma WiFi, la IP que imprimió el Broker y **Permitir acceso** |

## 5. Documentos

* [docs/01-estilo-message-broker.md](docs/01-estilo-message-broker.md): el estilo, los canales y los escenarios de calidad.
* [docs/02-diseno.md](docs/02-diseno.md): CU-01, capas, componentes, DTOs y pantallas.
* [docs/03-partida.md](docs/03-partida.md): CU-02 a CU-05, reglas, subsistema Partida y estadísticas.
* El modelo de StarUML (4+1 vistas), los .jar y el reporte final se entregan aparte (Google Drive y la tarea).

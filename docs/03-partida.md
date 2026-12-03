# Diseño de la partida (CU-02 a CU-05)

La sala (CU-01) está en [02-diseno.md](02-diseno.md). Aquí está lo que se agregó en la Unidad III: la partida completa, desde que todos están listos hasta que se guardan las estadísticas.

## 1. Casos de uso

| CU | Responsable | Flujo básico (resumen) | Flujos alternos |
|---|---|---|---|
| **CU-02 Iniciar partida** | Ricardo | Todos listos → "La partida comenzará en 3..." → el ServidorPartida crea la partida con los jugadores de la sala (en el orden en que entraron, fichas en casa) → cada jugador ve el tablero → empieza el primero que entró | **A1** el ServidorPartida no responde: mensaje y regresa a "Crea tu perfil". **A2** alguien se desconecta antes de unirse: cuenta como abandono |
| **CU-03 Lanzar dado y mover ficha** | Jenny | LANZAR DADOS → se ven los dos dados en todas las computadoras y se marcan las fichas que se pueden mover → clic en una ficha marcada → se mueve la suma → pasa el turno | **A1** sin movimientos, pasa el turno. **A2** par: vuelve a tirar (máximo 3). **A3** come ficha: la rival regresa a su casa, 20 de premio. **A4** llega a la meta: 10 de premio. **A5** no es su turno: "No es tu turno, le toca a X". **A6** ficha no válida: solo responden las marcadas |
| **CU-04 Abandonar partida** | Juan Diego | ABANDONAR (o cerrar la ventana) → "¿Seguro que quieres abandonar la partida?" → Sí → sus fichas se quitan, los demás ven "X (salió)" → regresa a "Crea tu perfil" | **A1** No: sigue jugando. **A2** se pierde la conexión: el broker avisa y cuenta como abandono. **A3** solo queda uno: gana (CU-05). **A4** quiere volver a entrar: "La partida ya comenzó" |
| **CU-05 Terminar partida y registrar estadísticas** | Juan Diego | Se declara al ganador y los lugares → se guardan las estadísticas en MySQL → pantalla GANADOR con 2º, 3º y 4º → la sala queda libre → JUGAR DE NUEVO o Salir | **A1** error de base de datos: se escribe en la consola del servidor y los jugadores igual ven al ganador |

La especificación completa de cada CU está en la *Documentation* del caso de uso en el modelo de StarUML.

## 2. Reglas (`PartidaBO`)

* Se lanzan **dos dados** y la ficha avanza la suma.
* Una ficha sale de su casa si un dado es **5** o si la suma es 5; al salir avanza lo que sobra.
* El recorrido tiene 68 casillas; cada color sale de una casilla distinta (`Tablero.salida`). Hay 12 casillas seguras.
* Si cae donde hay una ficha rival (y no es casilla segura) la rival regresa a su casa y el jugador cuenta **20** casillas de premio con una de sus fichas.
* A la meta se entra con el número exacto, o con uno solo de los dados; al llegar se cuentan **10** casillas de premio.
* Si la suma es par vuelve a tirar, máximo **3** tiradas seguidas.
* Si ninguna ficha se puede mover pasa el turno.
* Gana el primero que mete sus 4 fichas (para probar rápido se puede jugar a 1 ficha: `java -jar ServidorPartida.jar localhost 5000 1`).
* Lugares al terminar: el ganador, luego los que siguieron jugando (más fichas en la meta y, si empatan, el que avanzó más) y al final los que abandonaron (el último en irse queda más arriba).

Las reglas **solo** existen en el ServidorPartida. Los jugadores mandan peticiones ("quiero tirar", "quiero mover la ficha 2") y reciben una `PartidaDTO` para dibujar.

## 3. Componentes nuevos

| Módulo | Clases | Depende de |
|---|---|---|
| `InterfacesPartida` | `IFachadaPartida`, `IObservadorPartida`, `PartidaException` | DTOs |
| `Partida` | `FachadaPartida` | InterfacesPartida, Broker |
| `ServidorPartida` | `MainServidorPartida`, `ServicioPartida`, `PartidaBO`, `Jugador`, `Ficha`, `Dado`, `Tablero`, `EstadisticasBO` | InterfacesPartida, Broker, Persistencia |

Además se agregaron clases en módulos que ya existían (sin cambiar las de la Unidad II):

* `DTOs`: `PartidaDTO`, `JugadorPartidaDTO`, `MovimientoDTO`, `RespuestaPartidaDTO`, `ProtocoloPartida`.
* `Persistencia`: `IEstadisticaDAO`, `EstadisticaDAOMySQL`, `Estadistica`, `IPartidaDAO`, `PartidaDAOMySQL`, `RegistroPartida`; dos métodos en `FabricaDAO` y dos tablas en `parchis.sql`.
* `Presentacion`: `ControlPartida`, `PantallaPartida`, `PantallaGanador`; `PanelTablero` ahora dibuja las fichas y recibe los clics. `PantallaTablero` se borró.
* `Fabrica`: `crearFachadaPartida()`.

`Broker`, `Sala`, `SalaMock`, `InterfacesSala` y `ServidorSala` **no se modificaron**: la partida solo usa canales nuevos.

## 4. `IFachadaPartida`

| Operación | CU | Mensaje |
|---|---|---|
| `PartidaDTO unirse(nombre)` | CU-02 | `UNIRSE` |
| `void lanzarDado(nombre)` | CU-03 | `LANZAR_DADO` |
| `void moverFicha(nombre, numeroFicha)` | CU-03 | `MOVER_FICHA` (con un `MovimientoDTO`) |
| `void abandonar(nombre)` | CU-04 | `ABANDONAR` |
| `void agregarObservador(obs)` | — | (no usa red) |
| `void desconectar()` | CU-04, CU-05 | cierra la conexión con el broker |

Cada petición se publica en `partida.peticiones` y la fachada espera la `RESPUESTA` en su canal `cliente.<id>` máximo 5 segundos (si no llega, `PartidaException`: "El servidor de la partida no respondió"). Los cambios llegan por `partida.eventos` a `IObservadorPartida.partidaActualizada(partida)` en **todas** las computadoras.

## 5. Cómo funciona cada operación

**Inicio (CU-02).** `ServicioPartida` está suscrito a `sala.eventos`. Cuando llega una `SALA_ACTUALIZADA` con `partidaIniciada = true`, crea `new PartidaBO(sala.getJugadores(), new Dado(), fichasParaGanar)`. En cada computadora, al terminar la cuenta regresiva, `ControlSala` crea un `ControlPartida`, que llama a `unirse(nombre)` y abre la `PantallaPartida`.

**lanzarDado / moverFicha (CU-03).**
1. `PantallaPartida` → `ControlPartida.lanzarDado()` → `FachadaPartida.lanzarDado(nombre)` → publica `LANZAR_DADO`.
2. *Broker* → `ServicioPartida.mensajeRecibido(m)` → `PartidaBO.lanzarDado(nombre)` (valida el turno, tira, calcula las fichas que se pueden mover).
3. `ServicioPartida` publica `RESPUESTA` en `cliente.<id>` y `PARTIDA_ACTUALIZADA` en `partida.eventos`.
4. Todas las `FachadaPartida` reciben la `PartidaDTO` → `ControlPartida.partidaActualizada` → `PanelTablero` se redibuja. Solo el jugador en turno ve sus fichas marcadas y solo esas responden al clic.
5. `moverFicha` es igual con `MOVER_FICHA`; `PartidaBO.moverFicha` mueve, come, revisa la meta y el premio, y decide si vuelve a tirar o pasa el turno.

**abandonar (CU-04).** `ControlPartida` pregunta con un `JOptionPane`; si dice Sí llama a `abandonar(nombre)`, después `desconectar()` y `ControlSala.salirDeSala()`. `PartidaBO.abandonar` marca al jugador, regresa sus fichas a su casa y, si solo queda uno, termina la partida.

**Desconexión (CU-04 A2).** `ServicioPartida` también está suscrito a `broker.desconexiones`. Si llega `DESCONECTADO` de un cliente que estaba jugando, lo toma como abandono. Si un jugador sale de la sala durante la partida (por ejemplo se desconectó antes de unirse, CU-02 A2), también cuenta como abandono.

**Fin (CU-05).** Cuando `PartidaBO` queda terminada, `ServicioPartida` llama **una sola vez** a `EstadisticasBO.registrarPartida(partida)`, que usa `IEstadisticaDAO` e `IPartidaDAO` (de `FabricaDAO`) para sumar a cada jugador una partida jugada, ganada o abandonada y sus fichas comidas, y guardar el registro de la partida. Si falla MySQL solo se escribe el error. Cada `ControlPartida` ve `terminada = true`, cierra el tablero, sale de la sala y abre `PantallaGanador`.

## 6. Base de datos

```
estadisticas (nombre, partidas_jugadas, partidas_ganadas, partidas_abandonadas, fichas_comidas)
partidas     (ganador, numero_jugadores, fecha)
```

Para revisar: `SELECT * FROM estadisticas;` y `SELECT * FROM partidas;`.

## 7. Pruebas

`ServidorPartida/src/test/java/.../PartidaBOTest.java`: 14 pruebas con JUnit 5 de las reglas (CU-02 a CU-05), con un dado "cargado" para saber qué va a salir. Corren con **Clean and Build**.

## 8. En el modelo de StarUML

| Vista | Dónde | Diagramas |
|---|---|---|
| Casos de uso | `Use Case Model` | Casos de uso del sistema (Unidad III), CU-03 Lanzar dado y mover ficha |
| Análisis | `Logical View / Analisis / CU02_a_CU05_Partida` | Clases de análisis y DS de análisis de cada CU |
| Diseño | `Diseño / Negocios / interfacesPartida`, `Partida`, `ServidorPartida`, `DTO`; `Diseño / Datos / Persistencia`; `Diseño / Presentacion` | Clases de cada paquete y una secuencia por operación: unirse, lanzarDado, moverFicha, abandonar, iniciar partida, jugador desconectado, terminar partida y registrar estadísticas |
| Componentes | `Component View` | Vista de componentes (Unidad III) |
| Despliegue | `Deployment View` | Vista de despliegue (Unidad III) |

package parchis.presentacion;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;
import parchis.dtos.ColorFicha;
import parchis.dtos.JugadorPartidaDTO;
import parchis.dtos.PartidaDTO;

/**
 * Dibuja el tablero en forma de cruz (rejilla de 19 x 19 casillas, la misma de la
 * Unidad I): bases en las esquinas, brazos de 3 casillas y el centro con los
 * 4 triangulos. Encima dibuja las fichas segun la PartidaDTO que manda el servidor.
 *
 * Las fichas que el servidor marca como movibles (solo en el turno del jugador local)
 * llevan un anillo blanco y se les puede dar clic.
 */
class PanelTablero extends JPanel {

    private static final int N = 19;
    private static final double MARGEN = 2.4;   // espacio arriba y abajo para nombres y dados
    private static final int[] SEGUROS = {3, 8, 13, 20, 25, 30, 37, 42, 47, 54, 59, 64};
    private static final Point[] RECORRIDO = construirRecorrido();

    private final ControlPartida control;
    private PartidaDTO partida;
    private String nombreLocal;

    /** Fichas a las que se les puede dar clic (se recalculan en cada paint). */
    private final List<Ellipse2D> zonas = new ArrayList<>();
    private final List<Integer> numeroDeZona = new ArrayList<>();

    // pixeles por casilla y origen; se recalculan en cada paint
    private double s;
    private double ox;
    private double oy;

    PanelTablero(ControlPartida control) {
        this.control = control;
        setBackground(Estilo.FONDO);
        setPreferredSize(new Dimension(620, 700));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Integer numero = fichaEn(e.getX(), e.getY());
                if (numero != null) {
                    PanelTablero.this.control.moverFicha(numero);
                }
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean sobreFicha = fichaEn(e.getX(), e.getY()) != null;
                setCursor(Cursor.getPredefinedCursor(sobreFicha ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    void mostrar(PartidaDTO partida, String nombreLocal) {
        this.partida = partida;
        this.nombreLocal = nombreLocal;
        repaint();
    }

    private Integer fichaEn(int px, int py) {
        for (int i = 0; i < zonas.size(); i++) {
            if (zonas.get(i).contains(px, py)) {
                return numeroDeZona.get(i);
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        s = Math.min(getWidth() / (N + 1.0), getHeight() / (N + 2 * MARGEN));
        ox = (getWidth() - N * s) / 2;
        oy = (getHeight() - (N + 2 * MARGEN) * s) / 2 + MARGEN * s;

        dibujarTablero(g);
        zonas.clear();
        numeroDeZona.clear();
        if (partida != null) {
            for (JugadorPartidaDTO j : partida.getJugadores()) {
                dibujarEtiqueta(g, j);
            }
            dibujarFichas(g);
        }
        g.dispose();
    }


    private void dibujarTablero(Graphics2D g) {
        g.setColor(Estilo.TARJETA);
        g.fill(new RoundRectangle2D.Double(x(-0.3), y(-0.3), (N + 0.6) * s, (N + 0.6) * s, s, s));

        // casillas grises de los brazos
        for (int fila = 0; fila < N; fila++) {
            for (int col = 0; col < N; col++) {
                boolean brazoVertical = col >= 8 && col <= 10;
                boolean brazoHorizontal = fila >= 8 && fila <= 10;
                if (brazoVertical != brazoHorizontal) {
                    casilla(g, col, fila, new Color(245, 245, 245));
                }
            }
        }
        // casillas seguras con estrella
        for (int seguro : SEGUROS) {
            Point p = RECORRIDO[seguro];
            casilla(g, p.x, p.y, new Color(170, 170, 170));
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, (int) (s * 0.6)));
            g.drawString("★", (float) (x(p.x) + 0.2 * s), (float) (y(p.y) + 0.75 * s));
        }
        // pasillo y salida de cada color
        for (ColorFicha color : ColorFicha.values()) {
            for (int k = 1; k <= 7; k++) {
                Point p = pasillo(color, k);
                casilla(g, p.x, p.y, Estilo.colorDe(color));
            }
            Point salida = RECORRIDO[salida(color)];
            casilla(g, salida.x, salida.y, Estilo.colorDe(color));
        }
        // centro
        triangulo(g, ColorFicha.AMARILLO, 8, 8, 11, 8);
        triangulo(g, ColorFicha.ROJO, 11, 8, 11, 11);
        triangulo(g, ColorFicha.AZUL, 11, 11, 8, 11);
        triangulo(g, ColorFicha.VERDE, 8, 11, 8, 8);

        // bases (las de colores sin jugador quedan mas claras)
        for (ColorFicha color : ColorFicha.values()) {
            boolean activo = partida != null && jugadorDe(color) != null && !jugadorDe(color).isAbandono();
            Point o = origenBase(color);
            Color c = Estilo.colorDe(color);
            RoundRectangle2D base = new RoundRectangle2D.Double(x(o.x + 0.2), y(o.y + 0.2), 7.6 * s, 7.6 * s, s, s);
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), activo ? 90 : 45));
            g.fill(base);
            g.setColor(activo ? c : new Color(c.getRed(), c.getGreen(), c.getBlue(), 130));
            g.setStroke(new BasicStroke(activo ? 3f : 2f));
            g.draw(base);
            if (activo) {
                for (int n = 1; n <= 4; n++) {   // huecos vacios; las fichas se dibujan encima
                    Point2D.Double hueco = huecoEnCasa(color, n);
                    double r = 0.8 * s;
                    g.setColor(new Color(225, 225, 225));
                    g.fill(new Ellipse2D.Double(x(hueco.x) - r, y(hueco.y) - r, 2 * r, 2 * r));
                    g.setColor(c);
                    g.setStroke(new BasicStroke(1.5f));
                    g.draw(new Ellipse2D.Double(x(hueco.x) - r, y(hueco.y) - r, 2 * r, 2 * r));
                }
            }
        }
    }

    private void casilla(Graphics2D g, int col, int fila, Color relleno) {
        Rectangle2D r = new Rectangle2D.Double(x(col), y(fila), s, s);
        g.setColor(relleno);
        g.fill(r);
        g.setColor(new Color(140, 140, 140));
        g.setStroke(new BasicStroke(1f));
        g.draw(r);
    }

    private void triangulo(Graphics2D g, ColorFicha color, double x1, double y1, double x2, double y2) {
        Path2D t = new Path2D.Double();
        t.moveTo(x(x1), y(y1));
        t.lineTo(x(x2), y(y2));
        t.lineTo(x(9.5), y(9.5));
        t.closePath();
        g.setColor(Estilo.colorDe(color));
        g.fill(t);
    }


    private void dibujarFichas(Graphics2D g) {
        boolean miTurno = partida.getTurno().equalsIgnoreCase(nombreLocal) && !partida.isTerminada();

        // Primero se juntan las fichas por lugar para que no se encimen
        Map<String, List<Object[]>> porLugar = new HashMap<>();
        for (JugadorPartidaDTO j : partida.getJugadores()) {
            if (j.isAbandono()) {
                continue;
            }
            for (int n = 1; n <= PartidaDTO.FICHAS_POR_JUGADOR; n++) {
                Point2D.Double lugar = lugarDeFicha(j.getColor(), n, j.getPosicionFicha(n));
                String clave = lugar.x + "," + lugar.y;
                porLugar.computeIfAbsent(clave, k -> new ArrayList<>()).add(new Object[]{j, n, lugar});
            }
        }

        for (List<Object[]> fichas : porLugar.values()) {
            int total = fichas.size();
            for (int i = 0; i < total; i++) {
                JugadorPartidaDTO j = (JugadorPartidaDTO) fichas.get(i)[0];
                int numero = (Integer) fichas.get(i)[1];
                Point2D.Double lugar = (Point2D.Double) fichas.get(i)[2];
                int posicion = j.getPosicionFicha(numero);

                double radio;
                double cx = lugar.x;
                double cy = lugar.y;
                if (posicion == PartidaDTO.EN_CASA) {
                    radio = 0.7;
                } else if (posicion == PartidaDTO.META) {
                    radio = 0.28;
                } else {
                    radio = total > 1 ? 0.3 : 0.4;
                    cx += total > 1 ? (i - (total - 1) / 2.0) * 0.32 : 0;
                    cy += total > 1 ? ((i % 2) - 0.5) * 0.25 : 0;
                }

                boolean esMia = j.getNombre().equalsIgnoreCase(nombreLocal);
                boolean movible = miTurno && esMia && partida.getFichasMovibles().contains(numero);
                Ellipse2D forma = dibujarFicha(g, j.getColor(), numero, cx, cy, radio, movible,
                        posicion != PartidaDTO.META);
                if (movible) {
                    zonas.add(forma);
                    numeroDeZona.add(numero);
                }
            }
        }
    }

    private Ellipse2D dibujarFicha(Graphics2D g, ColorFicha color, int numero, double cx, double cy,
            double radio, boolean movible, boolean conNumero) {
        double r = radio * s;
        Ellipse2D ficha = new Ellipse2D.Double(x(cx) - r, y(cy) - r, 2 * r, 2 * r);
        if (movible) {
            double r2 = r + 0.18 * s;
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(x(cx) - r2, y(cy) - r2, 2 * r2, 2 * r2));
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(2f));
            g.draw(new Ellipse2D.Double(x(cx) - r2, y(cy) - r2, 2 * r2, 2 * r2));
        }
        g.setColor(Estilo.colorDe(color));
        g.fill(ficha);
        g.setColor(Estilo.colorDe(color).darker().darker());
        g.setStroke(new BasicStroke(1.5f));
        g.draw(ficha);
        if (conNumero) {
            g.setColor(color == ColorFicha.AMARILLO ? Color.BLACK : Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, Math.max(9, (int) (r * 1.1))));
            FontMetrics fm = g.getFontMetrics();
            String texto = String.valueOf(numero);
            g.drawString(texto, (float) (x(cx) - fm.stringWidth(texto) / 2.0),
                    (float) (y(cy) + fm.getAscent() / 2.0 - 2));
        }
        // la zona de clic es un poco mas grande que la ficha
        double rc = Math.max(r, 0.45 * s);
        return new Ellipse2D.Double(x(cx) - rc, y(cy) - rc, 2 * rc, 2 * rc);
    }

    /** Centro (en casillas) de donde va la ficha segun su posicion. */
    private Point2D.Double lugarDeFicha(ColorFicha color, int numero, int posicion) {
        if (posicion == PartidaDTO.EN_CASA) {
            return huecoEnCasa(color, numero);
        }
        if (posicion == PartidaDTO.META) {
            return lugarEnMeta(color, numero);
        }
        Point p;
        if (posicion <= PartidaDTO.ULTIMA_DEL_RECORRIDO) {
            p = RECORRIDO[(salida(color) + posicion) % RECORRIDO.length];
        } else {
            p = pasillo(color, posicion - PartidaDTO.ULTIMA_DEL_RECORRIDO);
        }
        return new Point2D.Double(p.x + 0.5, p.y + 0.5);
    }


    private void dibujarEtiqueta(Graphics2D g, JugadorPartidaDTO j) {
        boolean arriba = j.getColor() == ColorFicha.AMARILLO || j.getColor() == ColorFicha.ROJO;
        boolean izquierda = j.getColor() == ColorFicha.AMARILLO || j.getColor() == ColorFicha.VERDE;
        double ancho = 6.0;
        double alto = 1.7;
        double ex = izquierda ? 0 : N - ancho;
        double ey = arriba ? -MARGEN + 0.1 : N + 0.6;
        boolean tieneTurno = j.getNombre().equals(partida.getTurno()) && !partida.isTerminada();

        RoundRectangle2D caja = new RoundRectangle2D.Double(x(ex), y(ey), ancho * s, alto * s, s, s);
        g.setColor(tieneTurno ? new Color(255, 250, 205) : Color.WHITE);
        g.fill(caja);
        g.setColor(j.isAbandono() ? Color.GRAY : Estilo.colorDe(j.getColor()));
        g.setStroke(new BasicStroke(tieneTurno ? 4f : 2.5f));
        g.draw(caja);

        int tamAvatar = (int) (1.4 * s);
        Avatares.icono(j.getAvatar(), tamAvatar, false)
                .paintIcon(this, g, (int) (x(ex) + 0.2 * s), (int) (y(ey) + 0.15 * s));

        String texto = j.getNombre();
        if (j.isAbandono()) {
            texto += " (salió)";
        } else if (j.getFichasEnMeta() > 0) {
            texto += "  " + j.getFichasEnMeta() + "/4";
        }
        g.setColor(j.isAbandono() ? Color.GRAY : Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, (int) (s * 0.62)));
        g.drawString(texto, (float) (x(ex) + 1.8 * s), (float) (y(ey) + 1.1 * s));

        // dos dados junto al nombre: con valor solo los del ultimo que tiro
        boolean suyos = j.getNombre().equals(partida.getUltimoEnTirar());
        int d1 = suyos ? partida.getDado1() : 0;
        int d2 = suyos ? partida.getDado2() : 0;
        double tam = 1.4;
        double dx = izquierda ? ex + ancho + 0.3 : ex - 0.3 - 2 * tam - 0.2;
        dibujarDado(g, dx, ey + 0.15, tam, d1);
        dibujarDado(g, dx + tam + 0.2, ey + 0.15, tam, d2);
    }

    /** Dado con sus puntos. Si valor es 0 se dibuja en blanco (todavia no tira). */
    private void dibujarDado(Graphics2D g, double cx, double cy, double tam, int valor) {
        RoundRectangle2D cara = new RoundRectangle2D.Double(x(cx), y(cy), tam * s, tam * s, 0.35 * s, 0.35 * s);
        g.setColor(Color.WHITE);
        g.fill(cara);
        g.setColor(valor == 0 ? Color.LIGHT_GRAY : Color.BLACK);
        g.setStroke(new BasicStroke(2f));
        g.draw(cara);
        if (valor == 0) {
            return;
        }
        // posiciones de los puntos en una rejilla de 3 x 3
        int[][] puntos = {
            {},
            {4},
            {0, 8},
            {0, 4, 8},
            {0, 2, 6, 8},
            {0, 2, 4, 6, 8},
            {0, 2, 3, 5, 6, 8}
        };
        double r = tam * s * 0.09;
        for (int p : puntos[valor]) {
            double px = x(cx) + tam * s * (0.25 + 0.25 * (p % 3));
            double py = y(cy) + tam * s * (0.25 + 0.25 * (p / 3));
            g.fill(new Ellipse2D.Double(px - r, py - r, 2 * r, 2 * r));
        }
    }


    private double x(double casillas) {
        return ox + casillas * s;
    }

    private double y(double casillas) {
        return oy + casillas * s;
    }

    /** Las 68 casillas del recorrido en orden (misma numeracion que el servidor y la Unidad I). */
    private static Point[] construirRecorrido() {
        Point[] r = new Point[68];
        int i = 0;
        for (int fila = 7; fila >= 0; fila--) {
            r[i++] = new Point(10, fila);
        }
        r[i++] = new Point(9, 0);
        for (int fila = 0; fila <= 7; fila++) {
            r[i++] = new Point(8, fila);
        }
        for (int col = 7; col >= 0; col--) {
            r[i++] = new Point(col, 8);
        }
        r[i++] = new Point(0, 9);
        for (int col = 0; col <= 7; col++) {
            r[i++] = new Point(col, 10);
        }
        for (int fila = 11; fila <= 18; fila++) {
            r[i++] = new Point(8, fila);
        }
        r[i++] = new Point(9, 18);
        for (int fila = 18; fila >= 11; fila--) {
            r[i++] = new Point(10, fila);
        }
        for (int col = 11; col <= 18; col++) {
            r[i++] = new Point(col, 10);
        }
        r[i++] = new Point(18, 9);
        for (int col = 18; col >= 11; col--) {
            r[i++] = new Point(col, 8);
        }
        return r;
    }

    private static int salida(ColorFicha c) {
        return switch (c) {
            case AMARILLO -> 13;
            case VERDE -> 30;
            case AZUL -> 47;
            case ROJO -> 64;
        };
    }

    /** Pasillo de color hacia la meta, k = 1 junto a la orilla y k = 7 junto al centro. */
    private static Point pasillo(ColorFicha c, int k) {
        return switch (c) {
            case AMARILLO -> new Point(9, k);
            case VERDE -> new Point(k, 9);
            case AZUL -> new Point(9, 18 - k);
            case ROJO -> new Point(18 - k, 9);
        };
    }

    private static Point origenBase(ColorFicha c) {
        return switch (c) {
            case AMARILLO -> new Point(0, 0);
            case ROJO -> new Point(11, 0);
            case VERDE -> new Point(0, 11);
            case AZUL -> new Point(11, 11);
        };
    }

    private static Point2D.Double huecoEnCasa(ColorFicha c, int numero) {
        Point o = origenBase(c);
        double dx = (numero == 2 || numero == 4) ? 5.5 : 2.5;
        double dy = (numero == 3 || numero == 4) ? 5.5 : 2.5;
        return new Point2D.Double(o.x + dx, o.y + dy);
    }

    /** Las fichas que llegan a la meta se acomodan dentro del triangulo de su color. */
    private static Point2D.Double lugarEnMeta(ColorFicha c, int numero) {
        double desp = (numero - 2.5) * 0.4;
        return switch (c) {
            case AMARILLO -> new Point2D.Double(9.5 + desp, 8.55);
            case VERDE -> new Point2D.Double(8.55, 9.5 + desp);
            case AZUL -> new Point2D.Double(9.5 + desp, 10.45);
            case ROJO -> new Point2D.Double(10.45, 9.5 + desp);
        };
    }

    private JugadorPartidaDTO jugadorDe(ColorFicha color) {
        for (JugadorPartidaDTO j : partida.getJugadores()) {
            if (j.getColor() == color) {
                return j;
            }
        }
        return null;
    }
}

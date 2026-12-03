package parchis.presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import parchis.dtos.JugadorPartidaDTO;
import parchis.dtos.PartidaDTO;

/**
 * Pantalla del tablero (storyboard "Partida"). A la izquierda el tablero y a la
 * derecha de quien es el turno, lo que paso y los botones.
 */
public class PantallaPartida extends JFrame {

    // el HTML de Swing hace los px mas grandes, por eso es menor que el ancho del panel
    private static final int ANCHO_TEXTO = 145;

    private final ControlPartida control;
    private final String nombreLocal;
    private final PanelTablero tablero;

    private final JLabel lblTurnoDe = Estilo.etiqueta("Turno de", Estilo.NORMAL, Color.DARK_GRAY);
    private final JLabel lblTurno = Estilo.etiqueta(" ", Estilo.TITULO, Color.BLACK);
    private final JLabel lblIndicacion = Estilo.etiqueta(" ", Estilo.SUBTITULO, Estilo.AZUL_TEXTO);
    private final JLabel lblMensaje = Estilo.etiqueta(" ", Estilo.NORMAL, Color.DARK_GRAY);
    private final JLabel lblError = Estilo.etiqueta(" ", Estilo.NORMAL, Estilo.ROJO_ERROR);
    private final JButton btnLanzar = Estilo.boton("LANZAR DADOS");
    private final JButton btnAbandonar = Estilo.boton("ABANDONAR");

    public PantallaPartida(ControlPartida control, String nombreLocal) {
        super("Parchís - " + nombreLocal);
        this.control = control;
        this.nombreLocal = nombreLocal;
        this.tablero = new PanelTablero(control);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                control.abandonar(true);
            }
        });
        construir();
        pack();
        ajustarAPantalla();
        setLocationRelativeTo(null);
    }

    private void construir() {
        JPanel lado = new PanelRedondeado(Estilo.TARJETA, null, 24);
        lado.setLayout(new BoxLayout(lado, BoxLayout.Y_AXIS));
        lado.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        lado.setPreferredSize(new Dimension(240, 400));

        lado.add(Estilo.etiqueta("PARCHÍS", new Font("SansSerif", Font.BOLD, 30), Color.BLACK));
        lado.add(Box.createVerticalStrut(20));
        lado.add(lblTurnoDe);
        lado.add(lblTurno);
        lado.add(Box.createVerticalStrut(10));
        lado.add(lblIndicacion);
        lado.add(Box.createVerticalStrut(20));
        lado.add(lblMensaje);
        lado.add(Box.createVerticalStrut(10));
        lado.add(lblError);
        lado.add(Box.createVerticalGlue());

        btnLanzar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLanzar.addActionListener(e -> {
            lblError.setText(" ");
            control.lanzarDado();
        });
        lado.add(btnLanzar);
        lado.add(Box.createVerticalStrut(12));

        btnAbandonar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAbandonar.setBackground(new Color(240, 120, 120));
        btnAbandonar.addActionListener(e -> control.abandonar(false));
        lado.add(btnAbandonar);

        JPanel fondo = new JPanel(new BorderLayout(15, 0));
        fondo.setBackground(Estilo.FONDO);
        fondo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 15));
        fondo.add(tablero, BorderLayout.CENTER);
        fondo.add(lado, BorderLayout.EAST);
        setContentPane(fondo);
    }

    /** Redibuja todo con lo que mando el servidor. */
    void mostrar(PartidaDTO partida) {
        tablero.mostrar(partida, nombreLocal);

        JugadorPartidaDTO enTurno = partida.getJugador(partida.getTurno());
        boolean miTurno = partida.getTurno().equalsIgnoreCase(nombreLocal);
        lblTurnoDe.setText(miTurno ? " " : "Turno de");
        lblTurno.setText(miTurno ? "¡TU TURNO!" : partida.getTurno());
        lblTurno.setForeground(enTurno == null ? Color.BLACK : Estilo.colorTexto(enTurno.getColor()));

        String indicacion;
        if (!miTurno) {
            indicacion = "Espera tu turno.";
        } else if (partida.getPorMover() == 0) {
            indicacion = "Lanza los dados.";
        } else if (partida.isPremio()) {
            indicacion = "¡Premio! Cuenta " + partida.getPorMover() + " casillas con una ficha marcada.";
        } else {
            indicacion = "Avanza " + partida.getPorMover() + " casillas: da clic en una ficha marcada.";
        }
        lblIndicacion.setText(Estilo.centrado(indicacion, ANCHO_TEXTO));
        lblMensaje.setText(Estilo.centrado(partida.getMensaje(), ANCHO_TEXTO));

        btnLanzar.setEnabled(miTurno && partida.getPorMover() == 0);
        lblError.setText(" ");
    }

    void mostrarError(String error) {
        lblError.setText(Estilo.centrado(error, ANCHO_TEXTO));
    }

    /** En laptops con pantalla chica la ventana no debe salirse. */
    private void ajustarAPantalla() {
        Rectangle libre = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), libre.width), Math.min(getHeight(), libre.height));
    }
}

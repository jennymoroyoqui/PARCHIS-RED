package parchis.presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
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
 * Ultima pantalla del storyboard (CU-05): el ganador en grande y abajo
 * el 2°, 3° y 4° lugar. Las estadisticas ya las guardo el servidor.
 */
public class PantallaGanador extends JFrame {

    private final ControlPartida control;

    public PantallaGanador(ControlPartida control, PartidaDTO partida) {
        super("Parchís - Ganador");
        this.control = control;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                control.salir();
            }
        });
        construir(partida);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void construir(PartidaDTO partida) {
        PanelRedondeado tarjeta = new PanelRedondeado(Estilo.TARJETA, null, 24);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        tarjeta.add(Estilo.etiqueta("PARCHÍS", new Font("SansSerif", Font.BOLD, 30), Color.BLACK));
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(Estilo.etiqueta("GANADOR", Estilo.TITULO, Color.BLACK));
        tarjeta.add(Box.createVerticalStrut(12));

        JugadorPartidaDTO ganador = partida.getJugador(partida.getGanador());
        JLabel avatar = new JLabel(Avatares.icono(ganador == null ? null : ganador.getAvatar(), 120, false));
        avatar.setAlignmentX(CENTER_ALIGNMENT);
        tarjeta.add(avatar);
        tarjeta.add(Box.createVerticalStrut(10));

        PanelRedondeado cajaNombre = new PanelRedondeado(Color.WHITE,
                ganador == null ? Color.DARK_GRAY : Estilo.colorDe(ganador.getColor()), 16);
        cajaNombre.setLayout(new GridBagLayout());
        cajaNombre.setMaximumSize(new Dimension(240, 44));
        cajaNombre.setPreferredSize(new Dimension(240, 44));
        cajaNombre.add(Estilo.etiqueta(partida.getGanador(), Estilo.TITULO, Color.BLACK));
        tarjeta.add(cajaNombre);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(Estilo.etiqueta("¡GANADOR!", new Font("SansSerif", Font.BOLD, 24), new Color(40, 160, 40)));
        tarjeta.add(Box.createVerticalStrut(16));

        // los demas lugares
        List<String> posiciones = partida.getPosiciones();
        for (int i = 1; i < posiciones.size(); i++) {
            tarjeta.add(filaLugar(i + 1, partida.getJugador(posiciones.get(i))));
            tarjeta.add(Box.createVerticalStrut(6));
        }
        tarjeta.add(Box.createVerticalStrut(14));

        JButton btnOtra = Estilo.boton("JUGAR DE NUEVO");
        JButton btnSalir = Estilo.boton("Salir");
        btnOtra.addActionListener(e -> control.jugarDeNuevo(this));
        btnSalir.addActionListener(e -> control.salir());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        botones.setOpaque(false);
        botones.add(btnOtra);
        botones.add(btnSalir);
        tarjeta.add(botones);

        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(Estilo.FONDO);
        fondo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        fondo.add(tarjeta);
        setContentPane(fondo);
    }

    private JPanel filaLugar(int lugar, JugadorPartidaDTO j) {
        PanelRedondeado fila = new PanelRedondeado(Color.WHITE, null, 14);
        fila.setLayout(new BorderLayout(10, 0));
        fila.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        fila.setMaximumSize(new Dimension(300, 48));
        fila.setPreferredSize(new Dimension(300, 48));

        JLabel numero = new JLabel(lugar + "°");
        numero.setFont(Estilo.TITULO);
        fila.add(numero, BorderLayout.WEST);

        JPanel centro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        centro.setOpaque(false);
        centro.add(new JLabel(Avatares.icono(j.getAvatar(), 38, false)));
        JLabel nombre = new JLabel(j.getNombre() + (j.isAbandono() ? " (abandonó)" : ""));
        nombre.setFont(Estilo.SUBTITULO);
        nombre.setForeground(j.isAbandono() ? Color.GRAY : Estilo.colorTexto(j.getColor()));
        centro.add(nombre);
        fila.add(centro, BorderLayout.CENTER);
        return fila;
    }
}

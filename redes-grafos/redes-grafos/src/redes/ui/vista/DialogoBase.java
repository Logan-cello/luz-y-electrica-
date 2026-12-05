package redes.ui.vista;

import redes.ui.Tema;
import redes.ui.componentes.Boton;
import redes.ui.componentes.Iconos;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/** Diálogo oscuro sin decoración nativa, con cabecera arrastrable y pie de acciones. */
public class DialogoBase extends JDialog {
    private final JPanel contenido = new JPanel();
    private final JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final JPanel cabecera;
    private Point arrastre;

    public DialogoBase(Window owner, String titulo, String subtitulo, boolean modal, int ancho, int alto) {
        super(owner, modal ? ModalityType.APPLICATION_MODAL : ModalityType.MODELESS);
        setUndecorated(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBackground(Tema.FONDO);
        setResizable(false);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.FONDO);
        raiz.setBorder(BorderFactory.createLineBorder(Tema.BORDE, 1));

        cabecera = new JPanel(new BorderLayout(14, 0));
        cabecera.setBackground(Tema.FONDO_2);
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE_SUAVE),
                new EmptyBorder(17, 20, 15, 14)));

        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(titulo);
        t.setFont(Tema.fuente(Font.BOLD, 15.5f));
        t.setForeground(Tema.TEXTO);
        // Un margen mínimo evita que el último glifo quede recortado con escalados fraccionarios.
        t.setBorder(new EmptyBorder(0, 0, 0, 4));
        JLabel s = new JLabel(subtitulo == null ? " " : subtitulo);
        s.setFont(Tema.fuente(Font.PLAIN, 10.5f));
        s.setForeground(Tema.TEXTO_TENUE);
        s.setBorder(new EmptyBorder(0, 0, 0, 4));
        titulos.add(t);
        titulos.add(Box.createVerticalStrut(4));
        titulos.add(s);
        cabecera.add(titulos, BorderLayout.CENTER);

        Boton cerrar = new Boton(Iconos.Glifo.CERRAR, Boton.Variante.FANTASMA);
        cerrar.setToolTipText("Cerrar (Esc)");
        cerrar.addActionListener(e -> cerrar());
        cabecera.add(cerrar, BorderLayout.EAST);

        MouseAdapter mover = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { arrastre = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                if (arrastre == null) return;
                Point p = e.getLocationOnScreen();
                setLocation(p.x - arrastre.x, p.y - arrastre.y);
            }
            @Override public void mouseReleased(MouseEvent e) { arrastre = null; }
        };
        cabecera.addMouseListener(mover);
        cabecera.addMouseMotionListener(mover);

        contenido.setBackground(Tema.FONDO);
        contenido.setBorder(new EmptyBorder(20, 20, 18, 20));
        contenido.setLayout(new BorderLayout());

        pie.setOpaque(false);
        pie.setBorder(new EmptyBorder(0, 20, 20, 20));

        raiz.add(cabecera, BorderLayout.NORTH);
        raiz.add(contenido, BorderLayout.CENTER);
        raiz.add(pie, BorderLayout.SOUTH);
        setContentPane(raiz);
        getRootPane().registerKeyboardAction(e -> cerrar(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setPreferredSize(new Dimension(ancho, alto));
        pack();
    }

    public JPanel contenido() { return contenido; }
    public JPanel pie() { return pie; }

    public void abrir() {
        pack();
        Dimension d = getSize();
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        if (d.width > pantalla.width - 40) d.width = pantalla.width - 40;
        if (d.height > pantalla.height - 40) d.height = pantalla.height - 40;
        setSize(d);
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    public void cerrar() { dispose(); }
}

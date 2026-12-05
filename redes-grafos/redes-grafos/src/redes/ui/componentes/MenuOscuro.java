package redes.ui.componentes;

import redes.ui.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Menú desplegable pintado a mano. El LAF del sistema ignora los colores de
 * {@link JPopupMenu} y {@link JMenuItem}, así que el fondo y las opciones se
 * dibujan con la paleta de NEXO para garantizar contraste.
 */
public final class MenuOscuro extends JPopupMenu {
    public MenuOscuro() {
        setOpaque(true);
        setBackground(Tema.SUPERFICIE_2);
        setForeground(Tema.TEXTO);
        setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        setFont(Tema.fuente(Font.PLAIN, 12f));
    }

    public JMenuItem agregar(String texto, Iconos.Glifo glifo, Runnable accion) {
        Icon icono = glifo == null ? null : Iconos.icono(glifo, Tema.TEXTO_MEDIO, 14);
        OpcionOscura opcion = new OpcionOscura(texto, icono);
        opcion.addActionListener(e -> accion.run());
        add(opcion);
        return opcion;
    }

    public void separador() {
        JComponent linea = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(0, 1); }
            @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 1); }
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Tema.BORDE_SUAVE);
                g.drawLine(8, 0, Math.max(8, getWidth() - 8), 0);
            }
        };
        linea.setOpaque(false);
        add(linea);
    }

    @Override protected void paintComponent(Graphics g) {
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    /** Opción con fondo, selección y texto propios, independientes del LAF. */
    public static final class OpcionOscura extends JMenuItem {
        public OpcionOscura(String texto, Icon icono) {
            super(texto, icono);
            setOpaque(true);
            setBackground(Tema.SUPERFICIE_2);
            setForeground(Tema.TEXTO);
            setFont(Tema.fuente(Font.PLAIN, 12f));
            setBorder(new EmptyBorder(7, 12, 7, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setHorizontalAlignment(SwingConstants.LEADING);
        }

        @Override public Dimension getPreferredSize() {
            Dimension base = super.getPreferredSize();
            return new Dimension(Math.max(170, base.width), base.height);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean activa = getModel().isArmed() || getModel().isSelected();
            g2.setColor(activa ? Tema.SUPERFICIE_3 : getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());

            Insets ins = getInsets();
            int x = ins.left;
            Icon icono = getIcon();
            if (icono != null) {
                icono.paintIcon(this, g2, x, (getHeight() - icono.getIconHeight()) / 2);
                x += icono.getIconWidth() + 8;
            }
            g2.setFont(getFont());
            g2.setColor(isEnabled() ? getForeground() : Tema.TEXTO_TENUE);
            FontMetrics fm = g2.getFontMetrics();
            String texto = getText() == null ? "" : getText();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(texto, x, y);
            g2.dispose();
        }
    }
}

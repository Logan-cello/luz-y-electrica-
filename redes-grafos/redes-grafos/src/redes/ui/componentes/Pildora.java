package redes.ui.componentes;

import redes.ui.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Etiqueta compacta de estado con fondo traslúcido. */
public final class Pildora extends JLabel {
    private Color color = Tema.TEXTO_MEDIO;
    private boolean punto;

    public Pildora(String texto, Color color) {
        super(texto);
        setFont(Tema.fuente(Font.BOLD, 10f));
        setOpaque(false);
        setBorder(new EmptyBorder(5, 9, 5, 9));
        setColor(color);
    }

    public Pildora(String texto) { this(texto, Tema.TEXTO_MEDIO); }

    public void setColor(Color color) {
        this.color = color;
        setForeground(color);
        repaint();
    }

    public Color color() { return color; }

    public void conPunto(boolean punto) {
        this.punto = punto;
        setBorder(new EmptyBorder(5, punto ? 18 : 9, 5, 9));
        repaint();
    }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 2, d.height);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.alfa(color, 25));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.setColor(Tema.alfa(color, 76));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
        if (punto) {
            g2.setColor(color);
            int d = 5;
            g2.fillOval(8, (getHeight() - d) / 2, d, d);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

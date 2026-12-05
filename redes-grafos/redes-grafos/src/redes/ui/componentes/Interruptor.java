package redes.ui.componentes;

import redes.ui.Tema;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/** Interruptor visual para opciones de presentación. */
public final class Interruptor extends JComponent {
    private boolean encendido;
    private boolean hover;
    private Consumer<Boolean> alCambiar;

    public Interruptor(boolean encendido) {
        this.encendido = encendido;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(42, 24));
        setMaximumSize(new Dimension(42, 24));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            @Override public void mouseClicked(MouseEvent e) {
                Interruptor.this.encendido = !Interruptor.this.encendido;
                repaint();
                if (alCambiar != null) alCambiar.accept(Interruptor.this.encendido);
            }
        });
    }

    public void setAlCambiar(Consumer<Boolean> alCambiar) { this.alCambiar = alCambiar; }
    public boolean estaEncendido() { return encendido; }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fondo = encendido ? Tema.alfa(Tema.ACENTO, 115) : Tema.SUPERFICIE_3;
        if (hover) fondo = Tema.mezclar(fondo, Color.WHITE, 0.08);
        g2.setColor(fondo);
        g2.fillRoundRect(1, 2, getWidth() - 2, getHeight() - 4, getHeight(), getHeight());
        g2.setColor(encendido ? Tema.alfa(Tema.ACENTO, 160) : Tema.BORDE);
        g2.drawRoundRect(1, 2, getWidth() - 3, getHeight() - 5, getHeight(), getHeight());
        int d = getHeight() - 8;
        int x = encendido ? getWidth() - d - 4 : 4;
        g2.setColor(encendido ? Tema.ACENTO : Tema.TEXTO_MEDIO);
        g2.fillOval(x, 4, d, d);
        g2.dispose();
    }
}

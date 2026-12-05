package redes.ui.componentes;

import redes.ui.Tema;

import javax.swing.*;
import java.awt.*;

/** Barra de progreso plana dibujada con Graphics2D. */
public final class BarraProgreso extends JComponent {
    private double valor;
    private Color color = Tema.ACENTO;

    public BarraProgreso() {
        setOpaque(false);
        setPreferredSize(new Dimension(100, 7));
        setMinimumSize(new Dimension(20, 7));
    }

    public void setValor(double valor) {
        this.valor = Math.max(0, Math.min(1, valor));
        repaint();
    }

    public void setColor(Color color) {
        this.color = color;
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.alfa(Tema.BORDE, 150));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        int ancho = (int) Math.round(getWidth() * valor);
        if (ancho > 0) {
            g2.setColor(Tema.alfa(color, 220));
            g2.fillRoundRect(0, 0, Math.max(ancho, getHeight()), getHeight(), getHeight(), getHeight());
        }
        g2.dispose();
    }
}

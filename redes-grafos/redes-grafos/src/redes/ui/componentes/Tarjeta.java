package redes.ui.componentes;

import redes.ui.Tema;

import javax.swing.*;
import java.awt.*;

/** Panel con fondo y borde redondeados. */
public class Tarjeta extends JPanel {
    private Color fondo = Tema.SUPERFICIE;
    private Color borde = Tema.BORDE_SUAVE;
    private Color acento;
    private int radio = 13;

    public Tarjeta() {
        this(null);
    }

    public Tarjeta(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    }

    public void setFondo(Color fondo) { this.fondo = fondo; repaint(); }
    public void setBorde(Color borde) { this.borde = borde; repaint(); }
    public void setAcento(Color acento) { this.acento = acento; repaint(); }
    public void setRadio(int radio) { this.radio = radio; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio * 2, radio * 2);
        if (borde != null && borde.getAlpha() > 0) {
            g2.setColor(borde);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio * 2, radio * 2);
        }
        if (acento != null) {
            g2.setColor(Tema.alfa(acento, 120));
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(14, 1, getWidth() - 14, 1);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

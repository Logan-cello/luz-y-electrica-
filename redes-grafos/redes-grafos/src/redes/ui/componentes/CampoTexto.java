package redes.ui.componentes;

import redes.ui.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Campo de texto redondeado y coherente con el tema oscuro. */
public final class CampoTexto extends JTextField {
    private String marcador;

    public CampoTexto(String texto) {
        super(texto);
        setOpaque(false);
        setForeground(Tema.TEXTO);
        setCaretColor(Tema.ACENTO);
        setSelectionColor(Tema.alfa(Tema.ACENTO, 80));
        setSelectedTextColor(Tema.TEXTO);
        setFont(Tema.fuente(Font.PLAIN, 12.5f));
        setBorder(new EmptyBorder(0, 12, 0, 12));
        setPreferredSize(new Dimension(160, 36));
    }

    public CampoTexto() { this(""); }

    public void setMarcador(String marcador) { this.marcador = marcador; repaint(); }

    @Override public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.SUPERFICIE_2);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        g2.setColor(hasFocus() ? Tema.alfa(Tema.ACENTO, 170) : Tema.BORDE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        if (getText().isEmpty() && marcador != null && !hasFocus()) {
            g2.setColor(Tema.TEXTO_TENUE);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(marcador, 12, getHeight() / 2 + (fm.getAscent() - fm.getDescent()) / 2);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

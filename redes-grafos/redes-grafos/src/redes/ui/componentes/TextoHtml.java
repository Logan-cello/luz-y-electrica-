package redes.ui.componentes;

import redes.ui.Tema;

import javax.swing.*;
import java.awt.*;

/**
 * Etiqueta con texto HTML que adapta el ancho del párrafo al espacio real disponible.
 * Swing interpreta los píxeles CSS con un factor propio (habitualmente 1,3 en Windows),
 * por lo que un ancho fijo termina desbordando el panel o quedando bajo el scrollbar.
 */
public final class TextoHtml extends JLabel {
    private static Double factorCss;

    private final String texto;
    private int anchoCss = -1;
    private boolean ajustando;

    public TextoHtml(String texto, float tam, Color color) {
        this(texto, tam, color, Font.PLAIN);
    }

    public TextoHtml(String texto, float tam, Color color, int estilo) {
        this.texto = texto;
        setFont(Tema.fuente(estilo, tam));
        setForeground(color);
        setOpaque(false);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setHorizontalAlignment(SwingConstants.LEFT);
        setVerticalAlignment(SwingConstants.TOP);
        reescribir(520);
    }

    @Override public Dimension getPreferredSize() {
        int ancho = getWidth();
        if (ancho <= 0) {
            Container p = getParent();
            if (p != null && p.getWidth() > 0) {
                Insets in = p.getInsets();
                ancho = Math.max(0, p.getWidth() - in.left - in.right);
            }
        }
        if (ancho > 0) ajustar(ancho);
        return super.getPreferredSize();
    }

    @Override public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        if (ajustar(width) && height > 0) {
            Container p = getParent();
            if (p != null) p.revalidate();
        }
    }

    private boolean ajustar(int ancho) {
        if (ajustando || ancho <= 0) return false;
        Insets in = getInsets();
        int util = Math.max(40, ancho - in.left - in.right);
        int css = Math.max(30, (int) Math.floor(util / factorCss()) - 2);
        if (css == anchoCss) return false;
        reescribir(css);
        return true;
    }

    private void reescribir(int css) {
        ajustando = true;
        anchoCss = css;
        setText("<html><body style='width:" + css + "px'>" + escapar(texto) + "</body></html>");
        ajustando = false;
    }

    private static String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static double factorCss() {
        if (factorCss == null) {
            JLabel sonda = new JLabel("<html><body style='width:100px'>x</body></html>");
            Insets in = sonda.getInsets();
            factorCss = Math.max(1.0, (sonda.getPreferredSize().width - in.left - in.right) / 100.0);
        }
        return factorCss;
    }
}

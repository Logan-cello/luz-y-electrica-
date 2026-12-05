package redes.ui.componentes;

import redes.ui.Formato;
import redes.ui.Tema;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Botón plano con variantes visuales coherentes y soporte de estado activo. */
public final class Boton extends JButton {
    public enum Variante { PRIMARIO, SECUNDARIO, FANTASMA, PELIGRO, EXITO, OSCURO, ACENTO }

    private final Variante variante;
    private final Iconos.Glifo glifo;
    private boolean activo;
    private boolean alinearIzquierda;
    private boolean compacto;
    private int radio = 9;

    public Boton(String texto, Iconos.Glifo glifo, Variante variante) {
        super(texto);
        this.glifo = glifo;
        this.variante = variante;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Tema.fuente(Font.BOLD, 12f));
        setForeground(colorTexto());
        setMargin(new Insets(0, 12, 0, 12));
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder());
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { repaint(); }
            @Override public void mouseExited(MouseEvent e) { repaint(); }
        });
    }

    public Boton(String texto, Iconos.Glifo glifo) {
        this(texto, glifo, Variante.SECUNDARIO);
    }

    public Boton(Iconos.Glifo glifo, Variante variante) {
        this("", glifo, variante);
    }

    public Boton(Iconos.Glifo glifo) {
        this("", glifo, Variante.FANTASMA);
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
        repaint();
    }

    public boolean esActivo() { return activo; }

    public void setAlinearIzquierda(boolean alinearIzquierda) {
        this.alinearIzquierda = alinearIzquierda;
        repaint();
    }

    public void setCompacto(boolean compacto) {
        this.compacto = compacto;
        revalidate();
        repaint();
    }

    public void setRadio(int radio) { this.radio = radio; }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int alto = compacto ? 30 : 34;
        if (getText() == null || getText().isBlank()) return new Dimension(alto, alto);
        int ancho = fm.stringWidth(getText()) + 24 + (glifo != null ? 21 : 0);
        return new Dimension(Math.max(alto, ancho), alto);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        boolean hover = getModel().isRollover() && isEnabled();
        boolean pulsado = getModel().isPressed() && isEnabled();
        Color fondo = fondo(hover, pulsado);
        Color borde = borde(hover);
        Color texto = isEnabled() ? colorTexto() : Tema.TEXTO_TENUE;
        if (activo && isEnabled()) {
            fondo = Tema.alfa(Tema.ACENTO, hover ? 42 : 28);
            borde = Tema.alfa(Tema.ACENTO, 120);
            texto = Tema.ACENTO;
        }
        if (pulsado && activo) fondo = Tema.alfa(Tema.ACENTO, 55);

        if (fondo.getAlpha() > 0) {
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, w, h, radio * 2, radio * 2);
        }
        if (borde.getAlpha() > 0) {
            g2.setColor(borde);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, radio * 2, radio * 2);
        }
        if (hasFocus()) {
            g2.setColor(Tema.alfa(Tema.ACENTO, 150));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(2, 2, w - 5, h - 5, radio * 2, radio * 2);
        }

        FontMetrics fm = g2.getFontMetrics(getFont());
        String t = getText() == null ? "" : getText();
        int icono = compacto ? 14 : 15;
        int gap = t.isBlank() || glifo == null ? 0 : 7;
        int anchoTexto = t.isBlank() ? 0 : fm.stringWidth(t);
        int contenido = (glifo != null ? icono : 0) + gap + anchoTexto;
        int x = alinearIzquierda ? 12 : (w - contenido) / 2;
        int cy = h / 2;

        if (glifo != null) {
            Iconos.dibujar(g2, glifo, x, cy - icono / 2.0, icono, texto);
            x += icono + gap;
        }
        if (!t.isBlank()) {
            g2.setFont(getFont());
            g2.setColor(texto);
            String recortado = Formato.recortar(t, fm, Math.max(0, w - x - 10));
            g2.drawString(recortado, x, cy + (fm.getAscent() - fm.getDescent()) / 2);
        }
        g2.dispose();
    }

    private Color fondo(boolean hover, boolean pulsado) {
        double a = pulsado ? 0.9 : hover ? 0.65 : 0.35;
        return switch (variante) {
            case PRIMARIO -> Tema.mezclar(Tema.ACENTO, Color.WHITE, pulsado ? 0.10 : hover ? 0.16 : 0);
            case SECUNDARIO, OSCURO -> hover ? Tema.SUPERFICIE_3 : Tema.SUPERFICIE_2;
            case FANTASMA -> hover ? Tema.alfa(Tema.SUPERFICIE_3, 180) : Tema.alfa(Tema.SUPERFICIE_3, 0);
            case PELIGRO -> Tema.alfa(Tema.PELIGRO, (int) (18 + 22 * a));
            case EXITO -> Tema.alfa(Tema.EXITO, (int) (18 + 22 * a));
            case ACENTO -> Tema.alfa(Tema.ACENTO, (int) (22 + 20 * a));
        };
    }

    private Color borde(boolean hover) {
        return switch (variante) {
            case PRIMARIO -> Tema.ACENTO;
            case SECUNDARIO -> hover ? Tema.BORDE : Tema.BORDE_SUAVE;
            case OSCURO -> Tema.BORDE;
            case FANTASMA -> Tema.alfa(Tema.BORDE, 0);
            case PELIGRO -> Tema.alfa(Tema.PELIGRO, hover ? 110 : 70);
            case EXITO -> Tema.alfa(Tema.EXITO, hover ? 110 : 70);
            case ACENTO -> Tema.alfa(Tema.ACENTO, hover ? 130 : 85);
        };
    }

    private Color colorTexto() {
        return switch (variante) {
            case PRIMARIO -> new Color(0x06151D);
            case FANTASMA -> Tema.TEXTO_MEDIO;
            case PELIGRO -> Tema.PELIGRO;
            case EXITO -> Tema.EXITO;
            case ACENTO -> Tema.ACENTO;
            default -> Tema.TEXTO;
        };
    }
}

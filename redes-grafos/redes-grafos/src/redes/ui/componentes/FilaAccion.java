package redes.ui.componentes;

import redes.ui.Formato;
import redes.ui.Tema;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.Consumer;

/** Fila clicable con icono, título, detalle y flecha. */
public final class FilaAccion extends JComponent {
    private final Iconos.Glifo glifo;
    private final String titulo;
    private String detalle;
    private final Runnable accion;
    private Color acento;
    private boolean hover;
    private boolean activo;

    public FilaAccion(Iconos.Glifo glifo, String titulo, String detalle, Runnable accion) {
        this(glifo, titulo, detalle, Tema.ACENTO, accion);
    }

    public FilaAccion(Iconos.Glifo glifo, String titulo, String detalle, Color acento, Runnable accion) {
        this.glifo = glifo;
        this.titulo = titulo;
        this.detalle = detalle;
        this.acento = acento;
        this.accion = accion;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusable(true);
        setPreferredSize(new Dimension(200, 48));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            @Override public void mouseClicked(MouseEvent e) { ejecutar(); }
        });
        javax.accessibility.AccessibleContext accesible = getAccessibleContext();
        if (accesible != null) {
            accesible.setAccessibleName(titulo);
            accesible.setAccessibleDescription(detalle);
        }
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "accion");
        getActionMap().put("accion", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { ejecutar(); }
        });
    }

    private void ejecutar() { if (accion != null) accion.run(); }

    public void setDetalle(String detalle) { this.detalle = detalle; repaint(); }
    public void setAcento(Color acento) { this.acento = acento; repaint(); }
    public void setActivo(boolean activo) { this.activo = activo; repaint(); }
    public Consumer<Boolean> alCambiarActivo() { return b -> setActivo(b); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (hover || activo) {
            g2.setColor(activo ? Tema.alfa(Tema.ACENTO, 18) : Tema.alfa(Tema.SUPERFICIE_3, 165));
            g2.fillRoundRect(0, 1, getWidth(), getHeight() - 2, 10, 10);
        }
        if (activo) {
            g2.setColor(Tema.alfa(Tema.ACENTO, 90));
            g2.fillRoundRect(0, 7, 2, getHeight() - 14, 2, 2);
        }

        int tam = 30;
        g2.setColor(Tema.alfa(acento, 22));
        g2.fillRoundRect(9, (getHeight() - tam) / 2, tam, tam, 8, 8);
        Iconos.dibujar(g2, glifo, 16, (getHeight() - 15) / 2.0, 15, acento);

        g2.setFont(Tema.fuente(Font.BOLD, 11.8f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Tema.TEXTO);
        int tx = 49;
        g2.drawString(Formato.recortar(titulo, fm, getWidth() - tx - 32), tx,
                getHeight() / 2 - 1);
        if (detalle != null && !detalle.isBlank()) {
            g2.setFont(Tema.fuente(Font.PLAIN, 9.8f));
            FontMetrics fm2 = g2.getFontMetrics();
            g2.setColor(Tema.TEXTO_TENUE);
            g2.drawString(Formato.recortar(detalle, fm2, getWidth() - tx - 30), tx,
                    getHeight() / 2 + fm2.getAscent() - 1);
        }
        Iconos.dibujar(g2, Iconos.Glifo.CHEVRON, getWidth() - 23, getHeight() / 2.0 - 7, 14,
                Tema.TEXTO_TENUE);
        g2.dispose();
    }
}

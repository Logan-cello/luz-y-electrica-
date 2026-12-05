package redes.ui.componentes;

import redes.ui.Formato;
import redes.ui.Tema;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** Selector desplegable propio para evitar los colores claros de los combos nativos. */
public final class Selector<T> extends JComponent {
    private List<T> items = List.of();
    private Function<T, String> etiqueta = String::valueOf;
    private T seleccionado;
    private Consumer<T> alCambiar;
    private boolean hover;
    private String marcador = "Selecciona…";

    public Selector() {
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusable(true);
        setPreferredSize(new Dimension(180, 38));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { if (isEnabled()) abrir(); }
        });
        javax.accessibility.AccessibleContext accesible = getAccessibleContext();
        if (accesible != null) accesible.setAccessibleDescription("Selector de opciones");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "abrir");
        getActionMap().put("abrir", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { if (isEnabled()) abrir(); }
        });
    }

    public void setMarcador(String marcador) { this.marcador = marcador; repaint(); }

    public void setEtiqueta(Function<T, String> etiqueta) { this.etiqueta = etiqueta; }

    public void setAlCambiar(Consumer<T> alCambiar) { this.alCambiar = alCambiar; }

    public void setItems(List<T> items) {
        this.items = List.copyOf(items);
        if (seleccionado != null && !this.items.contains(seleccionado)) seleccionado = null;
        repaint();
    }

    public void setSeleccionado(T seleccionado) {
        this.seleccionado = seleccionado;
        repaint();
    }

    public T getSeleccionado() { return seleccionado; }

    private void abrir() {
        if (items.isEmpty()) return;
        MenuOscuro menu = new MenuOscuro();
        menu.setFocusable(false);
        for (T item : items) {
            JMenuItem opcion = menu.agregar(etiqueta.apply(item), null, () -> {
                seleccionado = item;
                repaint();
                if (alCambiar != null) alCambiar.accept(item);
            });
            opcion.setForeground(item.equals(seleccionado) ? Tema.ACENTO : Tema.TEXTO);
        }
        menu.show(this, 0, getHeight() + 4);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.SUPERFICIE_2);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        g2.setColor(!isEnabled() ? Tema.BORDE_SUAVE : hover ? Tema.alfa(Tema.ACENTO, 130) : Tema.BORDE);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

        String texto = seleccionado == null ? marcador : etiqueta.apply(seleccionado);
        g2.setFont(Tema.fuente(Font.PLAIN, 12.5f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(seleccionado == null ? Tema.TEXTO_TENUE : Tema.TEXTO);
        String recortado = Formato.recortar(texto, fm, getWidth() - 45);
        g2.drawString(recortado, 13, getHeight() / 2 + (fm.getAscent() - fm.getDescent()) / 2);
        Iconos.dibujar(g2, Iconos.Glifo.CHEVRON, getWidth() - 26, getHeight() / 2 - 8, 16,
                isEnabled() ? Tema.TEXTO_TENUE : Tema.BORDE);
        g2.dispose();
    }
}

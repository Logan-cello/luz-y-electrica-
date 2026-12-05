package redes.ui.layout;

import java.awt.*;
import java.util.function.IntSupplier;

/**
 * Apila componentes verticalmente a todo el ancho disponible, respetando su altura preferida.
 * Evita los centrados y recortes laterales que produce BoxLayout cuando los hijos tienen
 * anchos preferidos distintos dentro de una columna con scroll.
 */
public final class PilaLayout implements LayoutManager {
    private final IntSupplier separacion;

    public PilaLayout() {
        this(0);
    }

    public PilaLayout(int separacion) {
        this.separacion = () -> separacion;
    }

    @Override public void addLayoutComponent(String name, Component comp) { }
    @Override public void removeLayoutComponent(Component comp) { }

    @Override public Dimension preferredLayoutSize(Container parent) {
        return medir(parent, true);
    }

    @Override public Dimension minimumLayoutSize(Container parent) {
        return medir(parent, false);
    }

    private Dimension medir(Container parent, boolean preferido) {
        synchronized (parent.getTreeLock()) {
            Insets in = parent.getInsets();
            int ancho = 0;
            int alto = in.top + in.bottom;
            int visibles = 0;
            for (Component c : parent.getComponents()) {
                if (!c.isVisible()) continue;
                Dimension d = preferido ? c.getPreferredSize() : c.getMinimumSize();
                ancho = Math.max(ancho, d.width);
                alto += d.height;
                visibles++;
            }
            if (visibles > 1) alto += separacion.getAsInt() * (visibles - 1);
            return new Dimension(ancho + in.left + in.right, alto);
        }
    }

    @Override public void layoutContainer(Container parent) {
        synchronized (parent.getTreeLock()) {
            Insets in = parent.getInsets();
            int x = in.left;
            int y = in.top;
            int ancho = Math.max(0, parent.getWidth() - in.left - in.right);
            int gap = separacion.getAsInt();
            for (Component c : parent.getComponents()) {
                if (!c.isVisible()) continue;
                // Primero se fija el ancho real: algunos componentes calculan su altura
                // preferida en función del ancho disponible (texto con ajuste de línea).
                c.setBounds(x, y, ancho, 0);
                int alto = c.getPreferredSize().height;
                c.setBounds(x, y, ancho, alto);
                y += alto + gap;
            }
        }
    }
}

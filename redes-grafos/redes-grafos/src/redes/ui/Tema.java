package redes.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/** Paleta, tipografías y utilidades visuales compartidas por toda la interfaz. */
public final class Tema {
    private Tema() { }

    public static final Color FONDO = new Color(0x0A111D);
    public static final Color FONDO_2 = new Color(0x0C1624);
    public static final Color SUPERFICIE = new Color(0x111D2F);
    public static final Color SUPERFICIE_2 = new Color(0x16243A);
    public static final Color SUPERFICIE_3 = new Color(0x1C2D45);
    public static final Color BORDE = new Color(0x263A55);
    public static final Color BORDE_SUAVE = new Color(0x1B2B42);
    public static final Color TEXTO = new Color(0xE9F0FA);
    public static final Color TEXTO_MEDIO = new Color(0xA7B8CE);
    public static final Color TEXTO_TENUE = new Color(0x70849D);
    public static final Color ACENTO = new Color(0x3DD6F5);
    public static final Color ACENTO_OSCURO = new Color(0x0A3A48);
    public static final Color EXITO = new Color(0x3ED598);
    public static final Color ADVERTENCIA = new Color(0xF5C451);
    public static final Color PELIGRO = new Color(0xFF6B7A);
    public static final Color VIOLETA = new Color(0xB39DFF);
    public static final Color FUENTE = new Color(0x4CC9F0);
    public static final Color DISTRIBUCION = new Color(0x2DD4BF);
    public static final Color SUBESTACION = new Color(0xF5C451);
    public static final Color DISPOSITIVO = new Color(0xA9BACF);

    private static String familia;
    private static String mono;

    public static Font fuente(int estilo, float tam) {
        if (familia == null) familia = elegir("Segoe UI", "Inter", "SF Pro Text", "Roboto", "DejaVu Sans", "SansSerif");
        return new Font(familia, estilo, 1).deriveFont(tam);
    }

    public static Font mono(float tam) {
        if (mono == null) mono = elegir("Cascadia Mono", "JetBrains Mono", "Consolas", "DejaVu Sans Mono", "Monospaced");
        return new Font(mono, Font.PLAIN, 1).deriveFont(tam);
    }

    private static String elegir(String... candidatas) {
        var disponibles = java.util.Set.of(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String c : candidatas) if (disponibles.contains(c)) return c;
        return Font.SANS_SERIF;
    }

    public static Color alfa(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Color mezclar(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static Color colorTipo(redes.modelo.TipoNodo tipo) {
        return switch (tipo) {
            case FUENTE -> FUENTE;
            case DISTRIBUCION -> DISTRIBUCION;
            case SUBESTACION -> SUBESTACION;
            case DISPOSITIVO -> DISPOSITIVO;
        };
    }

    /** Instala un tema oscuro base para los controles Swing que no pintamos a mano. */
    public static void instalar() {
        UIManager.put("Panel.background", FONDO);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Label.font", fuente(Font.PLAIN, 12f));
        UIManager.put("TextField.background", SUPERFICIE_2);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextField.caretForeground", ACENTO);
        UIManager.put("TextField.selectionBackground", alfa(ACENTO, 70));
        UIManager.put("TextArea.background", SUPERFICIE);
        UIManager.put("TextArea.foreground", TEXTO_MEDIO);
        UIManager.put("CheckBox.background", FONDO);
        UIManager.put("CheckBox.foreground", TEXTO);
        UIManager.put("PopupMenu.background", SUPERFICIE_2);
        UIManager.put("PopupMenu.foreground", TEXTO);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(BORDE));
        UIManager.put("PopupMenu.font", fuente(Font.PLAIN, 12f));
        UIManager.put("MenuItem.background", SUPERFICIE_2);
        UIManager.put("MenuItem.foreground", TEXTO);
        UIManager.put("MenuItem.selectionBackground", SUPERFICIE_3);
        UIManager.put("MenuItem.selectionForeground", TEXTO);
        UIManager.put("MenuItem.font", fuente(Font.PLAIN, 12f));
        UIManager.put("Menu.background", SUPERFICIE_2);
        UIManager.put("Menu.foreground", TEXTO);
        UIManager.put("Menu.selectionBackground", SUPERFICIE_3);
        UIManager.put("Menu.selectionForeground", TEXTO);
        UIManager.put("ComboBox.background", SUPERFICIE_2);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.selectionBackground", alfa(ACENTO, 55));
        UIManager.put("ComboBox.selectionForeground", TEXTO);
        UIManager.put("ComboBox.buttonBackground", SUPERFICIE_2);
        UIManager.put("ComboBox.buttonHighlight", SUPERFICIE_3);
        UIManager.put("ComboBox.buttonShadow", BORDE);
        UIManager.put("ComboBox.buttonDarkShadow", FONDO);
        UIManager.put("ComboBox.disabledBackground", SUPERFICIE);
        UIManager.put("ComboBox.disabledForeground", TEXTO_TENUE);
        UIManager.put("ComboBox.font", fuente(Font.PLAIN, 12f));
        UIManager.put("List.background", SUPERFICIE);
        UIManager.put("List.foreground", TEXTO);
        UIManager.put("List.selectionBackground", alfa(ACENTO, 55));
        UIManager.put("List.selectionForeground", TEXTO);
        UIManager.put("List.font", fuente(Font.PLAIN, 12f));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumb", BORDE);
        UIManager.put("ScrollBar.track", FONDO);
        UIManager.put("ScrollPane.background", FONDO);
        UIManager.put("Viewport.background", FONDO);
        UIManager.put("Table.background", SUPERFICIE);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("Table.gridColor", BORDE_SUAVE);
        UIManager.put("Table.selectionBackground", alfa(ACENTO, 45));
        UIManager.put("Table.selectionForeground", TEXTO);
        UIManager.put("TableHeader.background", FONDO_2);
        UIManager.put("TableHeader.foreground", TEXTO_TENUE);
        UIManager.put("ToolTip.background", SUPERFICIE_3);
        UIManager.put("ToolTip.foreground", TEXTO);
        UIManager.put("ToolTip.font", fuente(Font.PLAIN, 11f));
        UIManager.put("OptionPane.background", FONDO);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("OptionPane.buttonBackground", SUPERFICIE_2);
        UIManager.put("OptionPane.buttonForeground", TEXTO);
    }

    public static JScrollPane scroll(Component vista) {
        JScrollPane sp = new JScrollPane(new VistaScroll(vista));
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        oscurecer(sp.getVerticalScrollBar());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(9, 0));
        return sp;
    }

    /** Aplica un desplazamiento oscuro y discreto a cualquier panel con scroll. */
    public static void oscurecerScroll(JScrollPane sp) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        oscurecer(sp.getVerticalScrollBar());
        oscurecer(sp.getHorizontalScrollBar());
    }

    private static void oscurecer(JScrollBar barra) {
        barra.setOpaque(false);
        barra.setUnitIncrement(18);
        barra.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = BORDE;
                trackColor = FONDO_2;
            }

            @Override protected JButton createDecreaseButton(int orientation) { return botonCero(); }
            @Override protected JButton createIncreaseButton(int orientation) { return botonCero(); }

            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }

            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty() || !barra.isEnabled()) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isThumbRollover() ? alfa(ACENTO, 150) : alfa(BORDE, 230));
                if (barra.getOrientation() == Adjustable.VERTICAL)
                    g2.fillRoundRect(r.x + 2, r.y + 2, Math.max(3, r.width - 4), Math.max(10, r.height - 4), 7, 7);
                else
                    g2.fillRoundRect(r.x + 2, r.y + 2, Math.max(10, r.width - 4), Math.max(3, r.height - 4), 7, 7);
                g2.dispose();
            }
        });
        barra.setPreferredSize(new Dimension(9, 9));
    }

    private static JButton botonCero() {
        JButton b = new JButton();
        Dimension cero = new Dimension(0, 0);
        b.setPreferredSize(cero);
        b.setMinimumSize(cero);
        b.setMaximumSize(cero);
        b.setFocusable(false);
        return b;
    }

    /** Contenedor que obliga a la vista a usar el ancho del viewport y conserva su altura. */
    private static final class VistaScroll extends JPanel implements Scrollable {
        VistaScroll(Component vista) {
            super(new BorderLayout());
            setOpaque(false);
            add(vista, BorderLayout.CENTER);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(18, visibleRect.height - 18);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    public static void borde(Component c, int top, int left, int bottom, int right) {
        if (c instanceof JComponent jc) jc.setBorder(new EmptyBorder(top, left, bottom, right));
    }
}

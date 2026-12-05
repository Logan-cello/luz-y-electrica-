package redes.ui.componentes;

import redes.ui.Tema;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

/** Tabla oscura reutilizable para los paneles de análisis. */
public final class TablaOscura extends JTable {
    public record Celda(String texto, Color color, boolean negrita, int alineacion) {
        public Celda(String texto, Color color) { this(texto, color, false, SwingConstants.LEFT); }
        public Celda(String texto) { this(texto, Tema.TEXTO, false, SwingConstants.LEFT); }
    }

    private final DefaultTableModel modelo;

    public TablaOscura(String... columnas) {
        modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        setModel(modelo);
        setBackground(Tema.SUPERFICIE);
        setForeground(Tema.TEXTO);
        setGridColor(Tema.BORDE_SUAVE);
        setShowHorizontalLines(true);
        setShowVerticalLines(false);
        setIntercellSpacing(new Dimension(0, 1));
        setRowHeight(36);
        setFont(Tema.fuente(Font.PLAIN, 10.5f));
        setSelectionBackground(Tema.alfa(Tema.ACENTO, 38));
        setSelectionForeground(Tema.TEXTO);
        setFillsViewportHeight(true);
        setFocusable(false);
        setRowSelectionAllowed(true);
        setColumnSelectionAllowed(false);
        setAutoResizeMode(AUTO_RESIZE_ALL_COLUMNS);
        setBorder(BorderFactory.createEmptyBorder());

        JTableHeader header = getTableHeader();
        header.setPreferredSize(new Dimension(0, 30));
        header.setReorderingAllowed(false);
        header.setBackground(Tema.FONDO_2);
        header.setForeground(Tema.TEXTO_TENUE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE_SUAVE));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                   boolean focused, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                l.setFont(Tema.fuente(Font.BOLD, 8.5f));
                l.setForeground(Tema.TEXTO_TENUE);
                l.setBackground(Tema.FONDO_2);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                l.setText(value == null ? "" : value.toString().toUpperCase(java.util.Locale.ROOT));
                return l;
            }
        });

        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                   boolean focused, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, selected, false, row, column);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                l.setFont(Tema.fuente(Font.PLAIN, 10.5f));
                l.setForeground(selected ? Tema.TEXTO : Tema.TEXTO_MEDIO);
                l.setBackground(selected ? Tema.alfa(Tema.ACENTO, 38) : Tema.SUPERFICIE);
                l.setHorizontalAlignment(SwingConstants.LEFT);
                if (value instanceof Celda c) {
                    l.setText(c.texto());
                    l.setForeground(selected ? Tema.TEXTO : c.color());
                    l.setFont(Tema.fuente(c.negrita() ? Font.BOLD : Font.PLAIN, 10.5f));
                    l.setHorizontalAlignment(c.alineacion());
                } else {
                    l.setText(value == null ? "" : value.toString());
                }
                return l;
            }
        });
    }

    public void filas(List<Object[]> filas) {
        modelo.setRowCount(0);
        for (Object[] f : filas) modelo.addRow(f);
    }

    public void agregar(Object... fila) { modelo.addRow(fila); }

    public void vaciar() { modelo.setRowCount(0); }

    public DefaultTableModel modelo() { return modelo; }

    public void anchos(int... anchos) {
        for (int i = 0; i < anchos.length && i < getColumnModel().getColumnCount(); i++)
            getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
    }

    public JScrollPane enScroll() {
        JScrollPane sp = new JScrollPane(this);
        Tema.oscurecerScroll(sp);
        sp.getViewport().setBackground(Tema.SUPERFICIE);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }
}

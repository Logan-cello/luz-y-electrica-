package redes.ui.vista;

import redes.modelo.Arista;
import redes.modelo.Nodo;
import redes.modelo.Red;
import redes.ui.*;
import redes.ui.componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Selector visual para registrar una falla o reparar un componente existente. */
public final class DialogoFalla extends DialogoBase {
    private final Red red;
    private final boolean reparar;
    private final DefaultListModel<Item> modelo = new DefaultListModel<>();
    private final JList<Item> lista = new JList<>(modelo);
    private final CampoTexto buscar = new CampoTexto();
    private final Boton tipoNodos;
    private final Boton tipoAristas;
    private final Boton aceptar;
    private final JLabel pista = new JLabel(" ");
    private boolean mostrandoNodos = true;
    private Seleccion resultado = Seleccion.VACIA;

    private record Item(Seleccion seleccion, String titulo, String meta, boolean arista, boolean caida) { }

    public DialogoFalla(Window owner, Red red, Seleccion preseleccion, boolean reparar) {
        super(owner, reparar ? "Reparar componente" : "Registrar nueva falla",
                reparar ? "Selecciona un nodo o una conexión fuera de servicio"
                        : "Selecciona el componente que dejará de funcionar",
                true, 610, 570);
        this.red = red;
        this.reparar = reparar;

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setOpaque(false);
        JPanel superior = new JPanel();
        superior.setOpaque(false);
        superior.setLayout(new BoxLayout(superior, BoxLayout.Y_AXIS));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        filtros.setOpaque(false);
        tipoNodos = new Boton("Nodos", Iconos.Glifo.NODO, Boton.Variante.FANTASMA);
        tipoAristas = new Boton("Conexiones", Iconos.Glifo.ARISTA, Boton.Variante.FANTASMA);
        tipoNodos.addActionListener(e -> cambiarTipo(true));
        tipoAristas.addActionListener(e -> cambiarTipo(false));
        filtros.add(tipoNodos);
        filtros.add(tipoAristas);
        superior.add(filtros);
        superior.add(Box.createVerticalStrut(10));
        buscar.setMarcador("Buscar por id, nombre o tipo…");
        buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
        superior.add(buscar);
        raiz.add(superior, BorderLayout.NORTH);

        lista.setBackground(Tema.SUPERFICIE);
        lista.setForeground(Tema.TEXTO);
        lista.setSelectionBackground(Tema.alfa(Tema.ACENTO, 45));
        lista.setSelectionForeground(Tema.TEXTO);
        lista.setFixedCellHeight(48);
        lista.setBorder(new EmptyBorder(5, 5, 5, 5));
        lista.setCellRenderer(new Renderizador());
        lista.addListSelectionListener(e -> actualizarBoton());
        lista.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && lista.getSelectedValue() != null) aceptar();
            }
        });
        JScrollPane scroll = new JScrollPane(lista);
        Tema.oscurecerScroll(scroll);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDE_SUAVE));
        scroll.getViewport().setBackground(Tema.SUPERFICIE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        raiz.add(scroll, BorderLayout.CENTER);

        pista.setFont(Tema.fuente(Font.PLAIN, 9.5f));
        pista.setForeground(Tema.TEXTO_TENUE);
        raiz.add(pista, BorderLayout.SOUTH);
        contenido().add(raiz, BorderLayout.CENTER);

        Boton cancelar = new Boton("Cancelar", null, Boton.Variante.FANTASMA);
        cancelar.addActionListener(e -> cerrar());
        aceptar = new Boton(reparar ? "Reparar seleccionado" : "Registrar falla",
                reparar ? Iconos.Glifo.REPARAR : Iconos.Glifo.FALLA,
                reparar ? Boton.Variante.EXITO : Boton.Variante.PELIGRO);
        aceptar.addActionListener(e -> aceptar());
        aceptar.setEnabled(false);
        pie().add(cancelar);
        pie().add(aceptar);

        if (preseleccion != null && !preseleccion.vacia()) mostrandoNodos = preseleccion.tipo() == Seleccion.Tipo.NODO;
        cambiarTipo(mostrandoNodos);
    }

    public Seleccion resultado() { return resultado; }

    private void cambiarTipo(boolean nodos) {
        mostrandoNodos = nodos;
        tipoNodos.setActivo(nodos);
        tipoAristas.setActivo(!nodos);
        filtrar();
    }

    private void filtrar() {
        String f = buscar.getText().trim().toLowerCase(Locale.ROOT);
        Seleccion antes = lista.getSelectedValue() == null ? null : lista.getSelectedValue().seleccion();
        modelo.clear();
        List<Item> items = new ArrayList<>();
        if (mostrandoNodos) {
            for (Nodo n : red.grafo().nodos()) {
                boolean caido = !red.escenario().nodoOperativo(n.id());
                if (caido != reparar) continue;
                String meta = n.id() + " · " + Formato.titulo(n.tipo().name()) + " · " + n.nombre();
                if (!f.isEmpty() && !meta.toLowerCase(Locale.ROOT).contains(f)) continue;
                items.add(new Item(Seleccion.nodo(n.id()), n.nombre(), meta, false, caido));
            }
        } else {
            for (Arista a : red.grafo().aristas()) {
                boolean caida = !red.escenario().aristaOperativa(a.id());
                if (caida != reparar) continue;
                String meta = "Entre " + red.grafo().nodo(a.origen()).nombre() + " y "
                        + red.grafo().nodo(a.destino()).nombre() + " · " + Formato.num(a.longitud()) + " m";
                String texto = a.id() + " " + meta;
                if (!f.isEmpty() && !texto.toLowerCase(Locale.ROOT).contains(f)) continue;
                items.add(new Item(Seleccion.arista(a.id()), "Conexión " + a.id(), meta, true, caida));
            }
        }
        items.sort(java.util.Comparator.comparing(Item::titulo, String.CASE_INSENSITIVE_ORDER));
        for (Item i : items) modelo.addElement(i);
        if (antes != null) {
            for (int i = 0; i < modelo.size(); i++) {
                if (modelo.get(i).seleccion().equals(antes)) { lista.setSelectedIndex(i); break; }
            }
        }
        if (lista.getSelectedIndex() < 0 && !modelo.isEmpty()) lista.setSelectedIndex(0);
        actualizarBoton();
        pista.setText(modelo.isEmpty()
                ? (reparar ? "No hay componentes averiados en esta categoría." : "Todos los componentes de esta categoría están operativos.")
                : modelo.size() + " componentes disponibles. Doble clic para confirmar.");
        pista.setForeground(modelo.isEmpty() ? Tema.ADVERTENCIA : Tema.TEXTO_TENUE);
        tipoNodos.setText("Nodos (" + contar(true) + ")");
        tipoAristas.setText("Conexiones (" + contar(false) + ")");
        revalidate();
    }

    private int contar(boolean nodos) {
        if (nodos)
            return (int) red.grafo().nodos().stream()
                    .filter(n -> red.escenario().nodoOperativo(n.id()) != reparar).count();
        return (int) red.grafo().aristas().stream()
                .filter(a -> red.escenario().aristaOperativa(a.id()) != reparar).count();
    }

    private void actualizarBoton() {
        aceptar.setEnabled(lista.getSelectedValue() != null);
        if (!modelo.isEmpty() && lista.getSelectedIndex() < 0) lista.setSelectedIndex(0);
    }

    private void aceptar() {
        Item item = lista.getSelectedValue();
        if (item == null) return;
        resultado = item.seleccion();
        cerrar();
    }

    private final class Renderizador extends JPanel implements ListCellRenderer<Item> {
        private final JLabel icono = new JLabel();
        private final JLabel titulo = new JLabel();
        private final JLabel meta = new JLabel();
        private final JLabel estado = new JLabel();

        Renderizador() {
            setLayout(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(4, 8, 4, 8));
            JPanel izq = new JPanel(new BorderLayout());
            izq.setOpaque(false);
            izq.setPreferredSize(new Dimension(32, 32));
            icono.setHorizontalAlignment(SwingConstants.CENTER);
            izq.add(icono, BorderLayout.CENTER);
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            titulo.setFont(Tema.fuente(Font.BOLD, 11.8f));
            titulo.setForeground(Tema.TEXTO);
            meta.setFont(Tema.fuente(Font.PLAIN, 9.5f));
            meta.setForeground(Tema.TEXTO_TENUE);
            estado.setFont(Tema.fuente(Font.BOLD, 8.5f));
            estado.setForeground(Tema.PELIGRO);
            centro.add(titulo);
            centro.add(Box.createVerticalStrut(2));
            centro.add(meta);
            add(izq, BorderLayout.WEST);
            add(centro, BorderLayout.CENTER);
            add(estado, BorderLayout.EAST);
        }

        @Override public Component getListCellRendererComponent(JList<? extends Item> list, Item value,
                                                               int index, boolean isSelected, boolean cellHasFocus) {
            Color fondo = isSelected ? Tema.alfa(Tema.ACENTO, 35) : Tema.SUPERFICIE;
            setBackground(fondo);
            setOpaque(true);
            icono.setIcon(Iconos.icono(value.arista() ? Iconos.Glifo.ARISTA : Iconos.Glifo.NODO,
                    value.arista() ? Tema.ACENTO : Tema.FUENTE, 17));
            titulo.setText(value.titulo());
            meta.setText(Formato.recortar(value.meta(), meta.getFontMetrics(meta.getFont()), 380));
            estado.setText(value.caida() ? "FUERA DE SERVICIO" : "OPERATIVO");
            estado.setForeground(value.caida() ? Tema.PELIGRO : Tema.EXITO);
            return this;
        }
    }
}

package redes.ui.vista;

import redes.ui.Tema;
import redes.ui.componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Selector de archivos propio, íntegramente oscuro. Sustituye a {@link JFileChooser}
 * porque el LAF del sistema pinta el selector nativo en claro y no respeta la paleta.
 */
public final class DialogoArchivo extends DialogoBase {
    private record Item(Path ruta, boolean carpeta) { }

    private final CampoTexto ruta = new CampoTexto();
    private final DefaultListModel<Item> modelo = new DefaultListModel<>();
    private final JList<Item> lista = new JList<>(modelo);
    private final JLabel error = new JLabel(" ");
    private final Boton abrir;
    private Path directorio;
    private Path resultado;

    public DialogoArchivo(Window owner, Path inicial) {
        super(owner, "Seleccionar archivo de red", "Solo carpetas y archivos .txt · doble clic para abrir", true, 700, 560);

        Path dir = inicial;
        if (dir != null && Files.isRegularFile(dir)) dir = dir.getParent();
        if (dir == null || !Files.isDirectory(dir)) dir = Path.of(System.getProperty("user.dir"));
        directorio = dir.toAbsolutePath().normalize();

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setOpaque(false);

        JPanel superior = new JPanel();
        superior.setOpaque(false);
        superior.setLayout(new BoxLayout(superior, BoxLayout.Y_AXIS));
        JLabel etiqueta = new JLabel("CARPETA ACTUAL");
        etiqueta.setFont(Tema.fuente(Font.BOLD, 8.8f));
        etiqueta.setForeground(Tema.TEXTO_TENUE);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        superior.add(etiqueta);
        superior.add(Box.createVerticalStrut(6));

        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        ruta.setText(directorio.toString());
        ruta.setToolTipText("Escribe una carpeta o un archivo .txt y pulsa Enter");
        ruta.addActionListener(e -> navegarDesdeRuta());
        fila.add(ruta, BorderLayout.CENTER);
        Boton subir = new Boton("Subir", null, Boton.Variante.SECUNDARIO);
        subir.addActionListener(e -> {
            Path padre = directorio.getParent();
            if (padre != null) irA(padre);
        });
        fila.add(subir, BorderLayout.EAST);
        superior.add(fila);
        raiz.add(superior, BorderLayout.NORTH);

        lista.setBackground(Tema.SUPERFICIE);
        lista.setForeground(Tema.TEXTO);
        lista.setSelectionBackground(Tema.alfa(Tema.ACENTO, 38));
        lista.setSelectionForeground(Tema.TEXTO);
        lista.setFixedCellHeight(46);
        lista.setBorder(new EmptyBorder(5, 5, 5, 5));
        lista.setCellRenderer(new Renderizador());
        lista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarBoton();
        });
        lista.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Item item = lista.getSelectedValue();
                    if (item != null) abrirItem(item);
                }
            }
        });
        lista.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "abrir");
        lista.getActionMap().put("abrir", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                Item item = lista.getSelectedValue();
                if (item != null) abrirItem(item);
            }
        });

        JPanel centro = new JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        JLabel subtitulo = new JLabel("CARPETAS Y REDES DISPONIBLES");
        subtitulo.setFont(Tema.fuente(Font.BOLD, 8.8f));
        subtitulo.setForeground(Tema.TEXTO_TENUE);
        centro.add(subtitulo, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(lista);
        Tema.oscurecerScroll(sp);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDE_SUAVE));
        sp.getViewport().setBackground(Tema.SUPERFICIE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        centro.add(sp, BorderLayout.CENTER);
        error.setFont(Tema.fuente(Font.PLAIN, 10.3f));
        error.setForeground(Tema.PELIGRO);
        centro.add(error, BorderLayout.SOUTH);
        raiz.add(centro, BorderLayout.CENTER);
        contenido().add(raiz, BorderLayout.CENTER);

        Boton cancelar = new Boton("Cancelar", null, Boton.Variante.FANTASMA);
        cancelar.addActionListener(e -> cerrar());
        abrir = new Boton("Abrir", Iconos.Glifo.DOCUMENTO, Boton.Variante.PRIMARIO);
        abrir.setEnabled(false);
        abrir.addActionListener(e -> {
            Item item = lista.getSelectedValue();
            if (item != null) abrirItem(item);
            else error.setText("Selecciona una carpeta o un archivo .txt.");
        });
        pie().add(cancelar);
        pie().add(abrir);

        actualizarLista();
        if (inicial != null && Files.isRegularFile(inicial)) {
            Path abs = inicial.toAbsolutePath().normalize();
            for (int i = 0; i < modelo.size(); i++) {
                if (modelo.get(i).ruta().equals(abs)) {
                    lista.setSelectedIndex(i);
                    lista.ensureIndexIsVisible(i);
                    break;
                }
            }
        }
    }

    /** Archivo elegido, o {@code null} si el diálogo se canceló. */
    public Path resultado() { return resultado; }

    private void navegarDesdeRuta() {
        String texto = ruta.getText().trim();
        if (texto.isEmpty()) return;
        try {
            Path p = Path.of(texto);
            if (!p.isAbsolute()) p = directorio.resolve(p);
            p = p.normalize();
            if (Files.isDirectory(p)) {
                irA(p);
            } else if (Files.isRegularFile(p)) {
                resultado = p;
                cerrar();
            } else {
                error.setText("La ruta no existe.");
            }
        } catch (RuntimeException e) {
            error.setText("Ruta inválida: " + e.getMessage());
        }
    }

    private void irA(Path dir) {
        if (dir == null || !Files.isDirectory(dir)) return;
        directorio = dir.toAbsolutePath().normalize();
        ruta.setText(directorio.toString());
        error.setText(" ");
        actualizarLista();
    }

    private void actualizarLista() {
        modelo.clear();
        List<Item> items = new ArrayList<>();
        try (var stream = Files.list(directorio)) {
            stream.filter(p -> Files.isDirectory(p)
                            || (Files.isRegularFile(p)
                            && p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt")))
                    .sorted(Comparator.comparing((Path p) -> !Files.isDirectory(p))
                            .thenComparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)))
                    .forEach(p -> items.add(new Item(p, Files.isDirectory(p))));
        } catch (IOException | SecurityException e) {
            error.setText("No se pudo leer la carpeta: " + e.getMessage());
        }
        items.forEach(modelo::addElement);
        actualizarBoton();
    }

    private void actualizarBoton() {
        abrir.setEnabled(lista.getSelectedValue() != null);
    }

    private void abrirItem(Item item) {
        if (item.carpeta()) {
            irA(item.ruta());
            return;
        }
        if (!Files.isRegularFile(item.ruta())) {
            error.setText("El archivo ya no existe.");
            actualizarLista();
            return;
        }
        resultado = item.ruta();
        cerrar();
    }

    private final class Renderizador extends JPanel implements ListCellRenderer<Item> {
        private final Icon iconoCarpeta = Iconos.icono(Iconos.Glifo.CARPETA, Tema.ADVERTENCIA, 18);
        private final Icon iconoArchivo = Iconos.icono(Iconos.Glifo.DOCUMENTO, Tema.ACENTO, 18);
        private final JLabel icono = new JLabel();
        private final JLabel nombre = new JLabel();
        private final JLabel detalle = new JLabel();

        Renderizador() {
            setLayout(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(4, 8, 4, 8));
            JPanel izquierda = new JPanel(new BorderLayout());
            izquierda.setOpaque(false);
            izquierda.setPreferredSize(new Dimension(30, 30));
            izquierda.add(icono, BorderLayout.CENTER);
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            nombre.setFont(Tema.fuente(Font.BOLD, 11.5f));
            nombre.setForeground(Tema.TEXTO);
            detalle.setFont(Tema.fuente(Font.PLAIN, 9.2f));
            detalle.setForeground(Tema.TEXTO_TENUE);
            centro.add(nombre);
            centro.add(Box.createVerticalStrut(2));
            centro.add(detalle);
            add(izquierda, BorderLayout.WEST);
            add(centro, BorderLayout.CENTER);
        }

        @Override public Component getListCellRendererComponent(JList<? extends Item> list, Item value,
                                                               int index, boolean selected, boolean focused) {
            setOpaque(true);
            setBackground(selected ? Tema.alfa(Tema.ACENTO, 35) : Tema.SUPERFICIE);
            icono.setIcon(value.carpeta() ? iconoCarpeta : iconoArchivo);
            nombre.setText(value.ruta().getFileName().toString());
            detalle.setText(value.carpeta() ? "Carpeta" : "Archivo de red .txt");
            return this;
        }
    }
}

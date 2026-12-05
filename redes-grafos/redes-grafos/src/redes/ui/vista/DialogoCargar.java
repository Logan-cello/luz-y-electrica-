package redes.ui.vista;

import redes.ui.Formato;
import redes.ui.Tema;
import redes.ui.componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.List;

/** Selector de archivos de red con listado de las redes disponibles en el proyecto. */
public final class DialogoCargar extends DialogoBase {
    private final CampoTexto ruta = new CampoTexto();
    private final JList<Path> lista = new JList<>();
    private final JLabel error = new JLabel(" ");
    private Path resultado;

    public DialogoCargar(Window owner, Path actual) {
        super(owner, "Cargar red", "Archivos de texto con instrucciones RED · PARAMETROS · NODO · ARISTA", true, 680, 560);
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setOpaque(false);

        JPanel superior = new JPanel();
        superior.setOpaque(false);
        superior.setLayout(new BoxLayout(superior, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("RUTA DEL ARCHIVO");
        t.setFont(Tema.fuente(Font.BOLD, 8.8f));
        t.setForeground(Tema.TEXTO_TENUE);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        superior.add(t);
        superior.add(Box.createVerticalStrut(6));
        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        ruta.setMarcador("datos/red_agua.txt");
        if (actual != null) ruta.setText(actual.toString());
        else ruta.setText("datos" + java.io.File.separator + "red_agua.txt");
        fila.add(ruta, BorderLayout.CENTER);
        Boton examinar = new Boton("Examinar…", Iconos.Glifo.DOCUMENTO, Boton.Variante.SECUNDARIO);
        examinar.addActionListener(e -> examinar());
        fila.add(examinar, BorderLayout.EAST);
        superior.add(fila);
        raiz.add(superior, BorderLayout.NORTH);

        List<Path> redes = escanear();
        lista.setListData(redes.toArray(Path[]::new));
        lista.setBackground(Tema.SUPERFICIE);
        lista.setForeground(Tema.TEXTO);
        lista.setSelectionBackground(Tema.alfa(Tema.ACENTO, 38));
        lista.setSelectionForeground(Tema.TEXTO);
        lista.setFixedCellHeight(46);
        lista.setBorder(new EmptyBorder(5, 5, 5, 5));
        lista.setCellRenderer(new Renderizador());
        lista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && lista.getSelectedValue() != null)
                ruta.setText(lista.getSelectedValue().toString());
        });
        lista.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && lista.getSelectedValue() != null) aceptar();
            }
        });
        JPanel centro = new JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        JLabel subt = new JLabel("REDES DISPONIBLES" + (redes.isEmpty() ? " · no se encontraron archivos .txt" : ""));
        subt.setFont(Tema.fuente(Font.BOLD, 8.8f));
        subt.setForeground(Tema.TEXTO_TENUE);
        centro.add(subt, BorderLayout.NORTH);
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
        Boton cargar = new Boton("Cargar red", Iconos.Glifo.CARGA, Boton.Variante.PRIMARIO);
        cargar.addActionListener(e -> aceptar());
        pie().add(cancelar);
        pie().add(cargar);

        for (Path p : redes) {
            if (ruta.getText().equals(p.toString())) {
                lista.setSelectedValue(p, true);
                break;
            }
        }
    }

    public Path resultado() { return resultado; }

    private void aceptar() {
        String texto = ruta.getText().trim();
        if (texto.isEmpty()) { error.setText("Indica la ruta de un archivo .txt."); return; }
        try {
            Path p = Path.of(texto);
            if (!p.isAbsolute()) p = Path.of(System.getProperty("user.dir")).resolve(p);
            p = p.normalize();
            if (!Files.isRegularFile(p)) { error.setText("No existe un archivo en esa ruta."); return; }
            resultado = p;
            cerrar();
        } catch (RuntimeException e) {
            error.setText("Ruta inválida: " + e.getMessage());
        }
    }

    private void examinar() {
        Path actual = Path.of(ruta.getText().isBlank() ? "." : ruta.getText().trim());
        DialogoArchivo dialogo = new DialogoArchivo(SwingUtilities.getWindowAncestor(this), actual);
        dialogo.abrir();
        Path elegido = dialogo.resultado();
        if (elegido != null) {
            ruta.setText(elegido.toString());
            error.setText(" ");
        }
    }

    private List<Path> escanear() {
        LinkedHashSet<Path> encontrados = new LinkedHashSet<>();
        // Solo carpetas de datos del proyecto: evita listar cualquier .txt del directorio
        // actual (por ejemplo, archivos de documentación o listas de fuentes).
        List<Path> raices = List.of(Path.of("datos"),
                Path.of("redes-grafos", "datos"), Path.of("redes-grafos", "redes-grafos", "datos"));
        for (Path r : raices) {
            if (!Files.isDirectory(r)) continue;
            try (var stream = Files.list(r)) {
                stream.filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt"))
                        .map(p -> p.toAbsolutePath().normalize())
                        .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                        .forEach(encontrados::add);
            } catch (IOException ignored) { }
        }
        List<Path> res = new ArrayList<>(encontrados);
        res.sort(Comparator.comparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)));
        return res;
    }

    private final class Renderizador extends JPanel implements ListCellRenderer<Path> {
        private final JLabel icono = new JLabel(Iconos.icono(Iconos.Glifo.DOCUMENTO, Tema.ACENTO, 18));
        private final JLabel nombre = new JLabel();
        private final JLabel rutaLbl = new JLabel();

        Renderizador() {
            setLayout(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(4, 8, 4, 8));
            JPanel izq = new JPanel(new BorderLayout());
            izq.setOpaque(false);
            izq.setPreferredSize(new Dimension(30, 30));
            izq.add(icono, BorderLayout.CENTER);
            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
            nombre.setFont(Tema.fuente(Font.BOLD, 11.5f));
            nombre.setForeground(Tema.TEXTO);
            rutaLbl.setFont(Tema.fuente(Font.PLAIN, 9.2f));
            rutaLbl.setForeground(Tema.TEXTO_TENUE);
            centro.add(nombre);
            centro.add(Box.createVerticalStrut(2));
            centro.add(rutaLbl);
            add(izq, BorderLayout.WEST);
            add(centro, BorderLayout.CENTER);
        }

        @Override public Component getListCellRendererComponent(JList<? extends Path> list, Path value,
                                                               int index, boolean selected, boolean focused) {
            setOpaque(true);
            setBackground(selected ? Tema.alfa(Tema.ACENTO, 35) : Tema.SUPERFICIE);
            nombre.setText(value.getFileName().toString());
            rutaLbl.setText(Formato.recortar(value.toString(), rutaLbl.getFontMetrics(rutaLbl.getFont()), 470));
            return this;
        }
    }
}

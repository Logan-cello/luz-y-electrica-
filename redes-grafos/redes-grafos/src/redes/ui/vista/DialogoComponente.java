package redes.ui.vista;

import redes.modelo.*;
import redes.ui.*;
import redes.ui.componentes.*;
import redes.ui.layout.PilaLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

/** Formulario visual para agregar un nodo o una conexión a la red cargada. */
public final class DialogoComponente extends DialogoBase {
    public enum Clase { NODO, ARISTA }

    private final Red red;
    private final Clase clase;
    private final JLabel error = new JLabel(" ");
    private Nodo nodo;
    private Arista arista;

    private DialogoComponente(Window owner, Red red, Clase clase, Seleccion preseleccion) {
        super(owner, clase == Clase.NODO ? "Agregar nodo" : "Agregar conexión",
                "El cambio se aplica a la simulación y no se guarda en el archivo de datos.",
                true, clase == Clase.NODO ? 590 : 570, clase == Clase.NODO ? 590 : 470);
        this.red = red;
        this.clase = clase;

        JPanel formulario = new JPanel();
        formulario.setOpaque(false);
        formulario.setLayout(new PilaLayout());

        Boton cancelar = new Boton("Cancelar", null, Boton.Variante.FANTASMA);
        cancelar.addActionListener(e -> cerrar());
        pie().add(cancelar);

        if (clase == Clase.NODO) {
            CampoTexto id = new CampoTexto();
            CampoTexto nombre = new CampoTexto();
            Selector<TipoNodo> tipo = new Selector<>();
            tipo.setItems(Arrays.asList(TipoNodo.values()));
            tipo.setEtiqueta(t -> Formato.titulo(t.name()));
            tipo.setSeleccionado(TipoNodo.DISTRIBUCION);
            CampoTexto capacidad = new CampoTexto("0");
            CampoTexto consumo = new CampoTexto("0");
            CampoTexto carga = new CampoTexto("0");
            formulario.add(fila("ID único", id));
            formulario.add(espacio());
            formulario.add(fila("Nombre visible", nombre));
            formulario.add(espacio());
            formulario.add(fila("Tipo", tipo));
            formulario.add(espacio());
            formulario.add(fila("Capacidad (0 = sin límite)", capacidad));
            formulario.add(espacio());
            formulario.add(fila("Consumo / demanda", consumo));
            formulario.add(espacio());
            formulario.add(fila("Carga inicial (fuentes)", carga));
            formulario.add(Box.createVerticalStrut(12));
            formulario.add(nota("Los consumidores son terminales. La carga inicial solo se usa en fuentes."));
            aceptarAccion(() -> {
                String nid = id.getText().trim();
                if (nid.isEmpty()) { fallo("El ID del nodo es obligatorio."); return; }
                if (red.grafo().existeNodo(nid)) { fallo("Ya existe un nodo con el ID «" + nid + "»."); return; }
                if (tipo.getSeleccionado() == null) { fallo("Selecciona un tipo de nodo."); return; }
                try {
                    double cap = numero(capacidad.getText(), "capacidad");
                    double dem = numero(consumo.getText(), "consumo");
                    double car = numero(carga.getText(), "carga inicial");
                    nodo = new Nodo(nid, tipo.getSeleccionado(),
                            nombre.getText().isBlank() ? nid : nombre.getText().trim(), cap, dem, car);
                    cerrar();
                } catch (IllegalArgumentException ex) {
                    fallo(ex.getMessage());
                }
            });
        } else {
            CampoTexto id = new CampoTexto();
            Selector<Nodo> origen = new Selector<>();
            Selector<Nodo> destino = new Selector<>();
            List<Nodo> nodos = List.copyOf(red.grafo().nodos());
            origen.setItems(nodos);
            destino.setItems(nodos);
            origen.setEtiqueta(n -> n.id() + " · " + n.nombre());
            destino.setEtiqueta(n -> n.id() + " · " + n.nombre());
            if (preseleccion != null && preseleccion.tipo() == Seleccion.Tipo.NODO && red.grafo().existeNodo(preseleccion.id())) {
                Nodo n = red.grafo().nodo(preseleccion.id());
                origen.setSeleccionado(n);
            }
            CampoTexto capacidad = new CampoTexto("0");
            CampoTexto longitud = new CampoTexto("0");
            formulario.add(fila("ID único", id));
            formulario.add(espacio());
            formulario.add(fila("Nodo origen", origen));
            formulario.add(espacio());
            formulario.add(fila("Nodo destino", destino));
            formulario.add(espacio());
            formulario.add(fila("Capacidad (0 = sin límite)", capacidad));
            formulario.add(espacio());
            formulario.add(fila("Longitud en metros", longitud));
            formulario.add(Box.createVerticalStrut(12));
            formulario.add(nota("La conexión es no dirigida. Puede haber más de una conexión entre los mismos nodos."));
            aceptarAccion(() -> {
                String aid = id.getText().trim();
                if (aid.isEmpty()) { fallo("El ID de la conexión es obligatorio."); return; }
                if (red.grafo().existeArista(aid)) { fallo("Ya existe una conexión con el ID «" + aid + "»."); return; }
                if (origen.getSeleccionado() == null || destino.getSeleccionado() == null) {
                    fallo("Selecciona el nodo origen y el nodo destino.");
                    return;
                }
                try {
                    double cap = numero(capacidad.getText(), "capacidad");
                    double lon = numero(longitud.getText(), "longitud");
                    arista = new Arista(aid, origen.getSeleccionado().id(), destino.getSeleccionado().id(), cap, lon);
                    cerrar();
                } catch (IllegalArgumentException ex) {
                    fallo(ex.getMessage());
                }
            });
        }

        error.setFont(Tema.fuente(Font.PLAIN, 10.3f));
        error.setForeground(Tema.PELIGRO);
        formulario.add(Box.createVerticalStrut(8));
        formulario.add(error);
        contenido().add(formulario, BorderLayout.NORTH);
    }

    private Boton aceptar;

    private void aceptarAccion(Runnable validacion) {
        aceptar = new Boton(clase == Clase.NODO ? "Crear nodo" : "Crear conexión",
                clase == Clase.NODO ? Iconos.Glifo.NODO : Iconos.Glifo.ARISTA, Boton.Variante.PRIMARIO);
        aceptar.addActionListener(e -> validacion.run());
        pie().add(aceptar);
    }

    public Nodo nodoCreado() { return nodo; }
    public Arista aristaCreada() { return arista; }

    private JPanel fila(String etiqueta, JComponent campo) {
        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(etiqueta);
        l.setFont(Tema.fuente(Font.PLAIN, 10.8f));
        l.setForeground(Tema.TEXTO_MEDIO);
        l.setPreferredSize(new Dimension(155, 30));
        p.add(l, BorderLayout.WEST);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(campo, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return p;
    }

    private Component espacio() { return Box.createVerticalStrut(9); }

    private JLabel nota(String s) {
        return new TextoHtml(s, 9.8f, Tema.TEXTO_TENUE);
    }

    private void fallo(String mensaje) {
        error.setText(mensaje == null ? "Datos inválidos." : mensaje);
        error.setForeground(Tema.PELIGRO);
        revalidate();
        repaint();
    }

    private static double numero(String texto, String campo) {
        try {
            double v = Double.parseDouble(texto.trim().replace(',', '.'));
            if (!Double.isFinite(v) || v < 0) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo «" + campo + "» debe ser un número finito no negativo.");
        }
    }

    public static Nodo pedirNodo(Window owner, Red red, Seleccion seleccion) {
        DialogoComponente d = new DialogoComponente(owner, red, Clase.NODO, seleccion);
        d.abrir();
        return d.nodoCreado();
    }

    public static Arista pedirArista(Window owner, Red red, Seleccion seleccion) {
        DialogoComponente d = new DialogoComponente(owner, red, Clase.ARISTA, seleccion);
        d.abrir();
        return d.aristaCreada();
    }
}

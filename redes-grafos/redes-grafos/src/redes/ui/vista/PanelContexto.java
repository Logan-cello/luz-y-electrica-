package redes.ui.vista;

import redes.algoritmos.FlujoCapacidad;
import redes.algoritmos.PlanReparacion;
import redes.modelo.Arista;
import redes.modelo.Nodo;
import redes.modelo.Red;
import redes.modelo.TipoRed;
import redes.ui.*;
import redes.ui.componentes.*;
import redes.ui.layout.PilaLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** Columna derecha: detalle contextual y acciones del elemento seleccionado. */
public final class PanelContexto extends JPanel {
    public interface Acciones {
        void registrarFallaNodo(String id);
        void repararNodo(String id);
        void registrarFallaArista(String id);
        void repararArista(String id);
        void seleccionar(Seleccion seleccion);
        void abrirAnalisis(PestanaAnalisis pestana);
        void limpiarSeleccion();
    }

    private final Acciones acciones;
    private final JPanel contenido = new JPanel();
    private final JScrollPane scroll;
    private final JLabel tipoSeleccion = new JLabel("SIN SELECCIÓN");
    private Red red;
    private AnalisisRed analisis;
    private Seleccion seleccion = Seleccion.VACIA;

    public PanelContexto(Acciones acciones) {
        this.acciones = acciones;
        setOpaque(false);
        setLayout(new BorderLayout(0, 8));
        setPreferredSize(new Dimension(320, 500));

        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("DETALLE");
        t.setFont(Tema.fuente(Font.BOLD, 8.8f));
        t.setForeground(Tema.TEXTO_TENUE);
        tipoSeleccion.setFont(Tema.fuente(Font.PLAIN, 10.5f));
        tipoSeleccion.setForeground(Tema.TEXTO_MEDIO);
        titulos.add(t);
        titulos.add(Box.createVerticalStrut(3));
        titulos.add(tipoSeleccion);
        cab.add(titulos, BorderLayout.CENTER);
        Boton cerrar = new Boton(Iconos.Glifo.CERRAR, Boton.Variante.FANTASMA);
        cerrar.setToolTipText("Quitar selección (Esc)");
        cerrar.addActionListener(e -> acciones.limpiarSeleccion());
        cab.add(cerrar, BorderLayout.EAST);
        add(cab, BorderLayout.NORTH);

        contenido.setOpaque(false);
        contenido.setLayout(new PilaLayout());
        contenido.setBorder(new EmptyBorder(0, 0, 8, 2));
        scroll = Tema.scroll(contenido);
        add(scroll, BorderLayout.CENTER);
    }

    public void actualizar(Red red, AnalisisRed analisis, Seleccion seleccion) {
        this.red = red;
        this.analisis = analisis;
        this.seleccion = seleccion == null ? Seleccion.VACIA : seleccion;
        contenido.removeAll();
        if (red == null) {
            tipoSeleccion.setText("SIN RED");
            contenido.add(vacio("Carga una red para consultar nodos y conexiones."));
        } else if (this.seleccion.vacia()) {
            tipoSeleccion.setText("Resumen de la red");
            construirSinSeleccion();
        } else if (this.seleccion.tipo() == Seleccion.Tipo.NODO) {
            if (red.grafo().existeNodo(this.seleccion.id())) {
                tipoSeleccion.setText("NODO · " + this.seleccion.id());
                construirNodo(red.grafo().nodo(this.seleccion.id()));
            } else {
                this.seleccion = Seleccion.VACIA;
                tipoSeleccion.setText("Resumen de la red");
                construirSinSeleccion();
            }
        } else {
            if (red.grafo().existeArista(this.seleccion.id())) {
                tipoSeleccion.setText("CONEXIÓN · " + this.seleccion.id());
                construirArista(red.grafo().arista(this.seleccion.id()));
            } else {
                this.seleccion = Seleccion.VACIA;
                tipoSeleccion.setText("Resumen de la red");
                construirSinSeleccion();
            }
        }
        contenido.add(Box.createVerticalGlue());
        contenido.revalidate();
        contenido.repaint();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    private void construirSinSeleccion() {
        Tarjeta resumen = tarjeta(Tema.ACENTO);
        resumen.setLayout(new PilaLayout());
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setOpaque(false);
        JLabel icono = new JLabel(Iconos.icono(Iconos.Glifo.RED, Tema.ACENTO, 32));
        fila.add(icono, BorderLayout.WEST);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new PilaLayout());
        JLabel nombre = new JLabel(red.nombre());
        nombre.setFont(Tema.fuente(Font.BOLD, 14f));
        nombre.setForeground(Tema.TEXTO);
        textos.add(nombre);
        textos.add(Box.createVerticalStrut(3));
        JLabel meta = new JLabel(red.tipo() + " · unidades " + red.tipo().unidadFlujo()
                + " / " + red.tipo().unidadCarga());
        meta.setFont(Tema.fuente(Font.PLAIN, 9.5f));
        meta.setForeground(Tema.TEXTO_TENUE);
        textos.add(meta);
        fila.add(textos, BorderLayout.CENTER);
        resumen.add(fila);
        resumen.add(Box.createVerticalStrut(12));
        resumen.add(filaDato("Dispositivos con servicio",
                analisis == null ? "—" : analisis.servidos().size() + " de " + analisis.totalDispositivos(),
                analisis != null && analisis.afectados().isEmpty() ? Tema.EXITO : Tema.TEXTO_MEDIO));
        resumen.add(filaDato("Demanda afectada",
                analisis == null ? "—" : Formato.num(analisis.demandaAfectada()) + " " + red.tipo().unidadFlujo(),
                analisis != null && analisis.demandaAfectada() > 0 ? Tema.ADVERTENCIA : Tema.TEXTO_MEDIO));
        resumen.add(filaDato("Fallas activas", String.valueOf(red.escenario().totalFallas()),
                red.escenario().totalFallas() > 0 ? Tema.PELIGRO : Tema.EXITO));
        resumen.add(filaDato("Distancia máxima", Formato.num(red.distanciaMaxima()) + " m", Tema.TEXTO_MEDIO));
        resumen.add(filaDato("Presión mínima", Formato.num(red.presionMinima(), 1) + " " + red.tipo().unidadCarga(),
                Tema.TEXTO_MEDIO));
        resumen.add(filaDato("Decaimiento", Formato.num(red.decaimientoPorUnidad(), 3) + " /m", Tema.TEXTO_MEDIO));
        contenido.add(envolver(resumen));
        contenido.add(Box.createVerticalStrut(10));

        Tarjeta recomendacion = tarjeta(Tema.ADVERTENCIA);
        recomendacion.setLayout(new PilaLayout());
        recomendacion.add(titulo("PRIORIDAD SUGERIDA"));
        recomendacion.add(Box.createVerticalStrut(8));
        if (analisis == null) {
            recomendacion.add(texto("El análisis está en curso.", Tema.TEXTO_TENUE, 10.5f));
        } else if (analisis.plan().isEmpty()) {
            JPanel ok = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            ok.setOpaque(false);
            ok.add(new JLabel(Iconos.icono(Iconos.Glifo.EXITO, Tema.EXITO, 16)));
            JLabel t = new JLabel("No hay reparaciones pendientes.");
            t.setFont(Tema.fuente(Font.PLAIN, 10.5f));
            t.setForeground(Tema.EXITO);
            ok.add(t);
            recomendacion.add(ok);
        } else {
            PlanReparacion.Paso primero = analisis.plan().get(0);
            JPanel tituloPaso = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            tituloPaso.setOpaque(false);
            JLabel id = new JLabel(primero.id());
            id.setFont(Tema.mono(13f));
            id.setForeground(Tema.ADVERTENCIA);
            tituloPaso.add(id);
            JLabel tipo = new JLabel("  " + Formato.titulo(primero.tipo()));
            tipo.setFont(Tema.fuente(Font.PLAIN, 10f));
            tipo.setForeground(Tema.TEXTO_TENUE);
            tituloPaso.add(tipo);
            recomendacion.add(tituloPaso);
            recomendacion.add(Box.createVerticalStrut(5));
            String detalle = "Restablece " + Formato.plural(primero.restablecidos().size(), "dispositivo", "dispositivos")
                    + " · costo " + Formato.num(primero.costo());
            recomendacion.add(texto(detalle, Tema.TEXTO_MEDIO, 10.5f));
            recomendacion.add(Box.createVerticalStrut(10));
            Boton ver = new Boton("Ver plan completo", Iconos.Glifo.PLAN, Boton.Variante.FANTASMA);
            ver.setAlinearIzquierda(true);
            ver.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            ver.addActionListener(e -> acciones.abrirAnalisis(PestanaAnalisis.PLAN));
            recomendacion.add(ver);
        }
        contenido.add(envolver(recomendacion));
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(envolver(tarjetaAyuda()));
    }

    private Tarjeta tarjetaAyuda() {
        Tarjeta t = tarjeta(Tema.BORDE);
        t.setLayout(new PilaLayout());
        t.add(titulo("EXPLORA LA RED"));
        t.add(Box.createVerticalStrut(7));
        t.add(texto("Haz clic en un nodo o en una tubería para ver su estado y las acciones disponibles.", Tema.TEXTO_TENUE, 10.2f));
        t.add(Box.createVerticalStrut(7));
        t.add(texto("Arrastra un nodo para moverlo. La topología lógica no cambia.", Tema.TEXTO_TENUE, 10.2f));
        return t;
    }

    private void construirNodo(Nodo n) {
        boolean caido = !red.escenario().nodoOperativo(n.id());
        boolean dispositivo = n.esDispositivo();
        boolean servido = analisis != null && analisis.servido(n.id());
        boolean alcanzado = analisis != null && analisis.alcanzado(n.id());
        Color acento = caido ? Tema.PELIGRO : Tema.colorTipo(n.tipo());

        Tarjeta identidad = tarjeta(acento);
        identidad.setLayout(new PilaLayout());
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setOpaque(false);
        fila.add(new BotonIconoNodo(n, red.tipo(), acento), BorderLayout.WEST);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new PilaLayout());
        JLabel nombre = new JLabel(n.nombre());
        nombre.setFont(Tema.fuente(Font.BOLD, 15f));
        nombre.setForeground(Tema.TEXTO);
        textos.add(nombre);
        textos.add(Box.createVerticalStrut(3));
        JLabel id = new JLabel(n.id() + "  ·  " + n.tipo().name());
        id.setFont(Tema.mono(9.5f));
        id.setForeground(Tema.TEXTO_TENUE);
        textos.add(id);
        textos.add(Box.createVerticalStrut(7));
        Pildora estado = new Pildora(estadoNodo(n, caido, dispositivo, servido, alcanzado));
        estado.setColor(colorEstadoNodo(n, caido, dispositivo, servido, alcanzado));
        estado.conPunto(true);
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(estado);
        textos.add(p);
        fila.add(textos, BorderLayout.CENTER);
        identidad.add(fila);

        Tarjeta datos = tarjeta(Tema.BORDE);
        datos.setLayout(new PilaLayout());
        datos.add(titulo("DATOS DEL NODO"));
        datos.add(Box.createVerticalStrut(7));
        if (n.esFuente()) {
            datos.add(filaDato("Carga inicial", Formato.num(n.cargaInicial()) + " " + red.tipo().unidadCarga(), Tema.TEXTO_MEDIO));
            datos.add(filaDato("Presión actual", presion(n.id()), Tema.EXITO));
        }
        if (dispositivo) {
            datos.add(filaDato("Demanda", Formato.num(n.consumo()) + " " + red.tipo().unidadFlujo(), Tema.TEXTO_MEDIO));
            datos.add(filaDato("Presión actual", presion(n.id()), servido ? Tema.EXITO : Tema.PELIGRO));
            FlujoCapacidad.Entrega entrega = analisis == null ? null : analisis.entrega(n.id());
            datos.add(filaDato("Flujo entregado", entrega == null ? "—"
                    : Formato.num(entrega.entregado()) + " / " + Formato.num(entrega.demanda()) + " " + red.tipo().unidadFlujo(),
                    entrega == null ? Tema.TEXTO_TENUE : entrega.deficit() > 1e-6 ? Tema.ADVERTENCIA : Tema.EXITO));
        }
        if (!n.esFuente() && !dispositivo) {
            datos.add(filaDato("Presión actual", presion(n.id()), alcanzado ? Tema.EXITO : Tema.PELIGRO));
        }
        datos.add(filaDato("Capacidad", Formato.capacidad(n.capacidad(), red.tipo().unidadFlujo()), Tema.TEXTO_MEDIO));
        datos.add(filaDato("Conexiones", String.valueOf(red.grafo().incidentes(n.id()).size()), Tema.TEXTO_MEDIO));
        if (caido) datos.add(filaDato("Estado", "Fuera de servicio", Tema.PELIGRO));

        Tarjeta conexiones = tarjeta(Tema.BORDE);
        conexiones.setLayout(new PilaLayout());
        List<Arista> incidentes = red.grafo().incidentes(n.id());
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(titulo("CONEXIONES"), BorderLayout.WEST);
        Pildora cuenta = new Pildora(String.valueOf(incidentes.size()), Tema.TEXTO_TENUE);
        cab.add(cuenta, BorderLayout.EAST);
        conexiones.add(cab);
        conexiones.add(Box.createVerticalStrut(6));
        if (incidentes.isEmpty()) {
            conexiones.add(texto("Sin conexiones registradas.", Tema.TEXTO_TENUE, 10f));
        } else {
            for (Arista a : incidentes) {
                String vecino = a.otroExtremo(n.id());
                conexiones.add(new FilaConexion(a, vecino));
            }
        }

        Tarjeta accionesCard = tarjeta(Tema.BORDE);
        accionesCard.setLayout(new PilaLayout());
        accionesCard.add(titulo("ACCIONES"));
        accionesCard.add(Box.createVerticalStrut(8));
        if (caido) {
            Boton reparar = new Boton("Reparar este nodo", Iconos.Glifo.REPARAR, Boton.Variante.EXITO);
            reparar.setAlinearIzquierda(true);
            reparar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            reparar.addActionListener(e -> acciones.repararNodo(n.id()));
            accionesCard.add(reparar);
        } else {
            Boton falla = new Boton("Registrar falla del nodo", Iconos.Glifo.FALLA, Boton.Variante.PELIGRO);
            falla.setAlinearIzquierda(true);
            falla.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            falla.addActionListener(e -> acciones.registrarFallaNodo(n.id()));
            accionesCard.add(falla);
        }
        accionesCard.add(Box.createVerticalStrut(5));
        if (dispositivo) {
            Boton analisisBtn = new Boton("Ver en análisis de servicio", Iconos.Glifo.ANALISIS, Boton.Variante.FANTASMA);
            analisisBtn.setAlinearIzquierda(true);
            analisisBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            analisisBtn.addActionListener(e -> acciones.abrirAnalisis(PestanaAnalisis.SERVICIO));
            accionesCard.add(analisisBtn);
        } else {
            Boton centro = new Boton("Centrar en el mapa", Iconos.Glifo.UBICACION, Boton.Variante.FANTASMA);
            centro.setAlinearIzquierda(true);
            centro.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            centro.addActionListener(e -> acciones.seleccionar(Seleccion.nodo(n.id())));
            accionesCard.add(centro);
        }

        contenido.add(envolver(identidad));
        contenido.add(Box.createVerticalStrut(9));
        contenido.add(envolver(datos));
        contenido.add(Box.createVerticalStrut(9));
        contenido.add(envolver(conexiones));
        contenido.add(Box.createVerticalStrut(9));
        contenido.add(envolver(accionesCard));
    }

    private void construirArista(Arista a) {
        boolean caida = !red.escenario().aristaOperativa(a.id());
        Nodo o = red.grafo().nodo(a.origen());
        Nodo d = red.grafo().nodo(a.destino());
        Color acento = caida ? Tema.PELIGRO : Tema.ACENTO;

        Tarjeta identidad = tarjeta(acento);
        identidad.setLayout(new PilaLayout());
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setOpaque(false);
        JLabel icono = new JLabel(Iconos.icono(Iconos.Glifo.ARISTA, acento, 30));
        icono.setPreferredSize(new Dimension(44, 44));
        icono.setHorizontalAlignment(SwingConstants.CENTER);
        fila.add(icono, BorderLayout.WEST);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new PilaLayout());
        JLabel nombre = new JLabel("Conexión " + a.id());
        nombre.setFont(Tema.fuente(Font.BOLD, 15f));
        nombre.setForeground(Tema.TEXTO);
        textos.add(nombre);
        textos.add(Box.createVerticalStrut(3));
        JLabel tramo = new JLabel(o.nombre() + "  ↔  " + d.nombre());
        tramo.setFont(Tema.fuente(Font.PLAIN, 9.8f));
        tramo.setForeground(Tema.TEXTO_TENUE);
        textos.add(tramo);
        textos.add(Box.createVerticalStrut(7));
        Pildora estado = new Pildora(caida ? "FUERA DE SERVICIO" : "OPERATIVA", caida ? Tema.PELIGRO : Tema.EXITO);
        estado.conPunto(true);
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(estado);
        textos.add(p);
        fila.add(textos, BorderLayout.CENTER);
        identidad.add(fila);

        Tarjeta datos = tarjeta(Tema.BORDE);
        datos.setLayout(new PilaLayout());
        datos.add(titulo("DATOS DE LA CONEXIÓN"));
        datos.add(Box.createVerticalStrut(7));
        datos.add(filaDato("Longitud", Formato.num(a.longitud()) + " m", Tema.TEXTO_MEDIO));
        datos.add(filaDato("Capacidad", Formato.capacidad(a.capacidad(), red.tipo().unidadFlujo()), Tema.TEXTO_MEDIO));
        datos.add(filaDato("Estado", caida ? "Fuera de servicio" : "Operativa", caida ? Tema.PELIGRO : Tema.EXITO));
        if (analisis != null && analisis.puentes().containsKey(a.id())) {
            var h = analisis.puente(a.id());
            datos.add(filaDato("Vulnerabilidad", h.aislados().isEmpty() ? "Puente con respaldo"
                    : "Puente crítico · " + h.aislados().size() + " aislados", Tema.ADVERTENCIA));
        }

        Tarjeta extremos = tarjeta(Tema.BORDE);
        extremos.setLayout(new PilaLayout());
        extremos.add(titulo("EXTREMOS"));
        extremos.add(Box.createVerticalStrut(7));
        extremos.add(enlaceNodo(o));
        extremos.add(Box.createVerticalStrut(4));
        extremos.add(enlaceNodo(d));

        Tarjeta accionesCard = tarjeta(Tema.BORDE);
        accionesCard.setLayout(new PilaLayout());
        accionesCard.add(titulo("ACCIONES"));
        accionesCard.add(Box.createVerticalStrut(8));
        if (caida) {
            Boton reparar = new Boton("Reparar esta conexión", Iconos.Glifo.REPARAR, Boton.Variante.EXITO);
            reparar.setAlinearIzquierda(true);
            reparar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            reparar.addActionListener(e -> acciones.repararArista(a.id()));
            accionesCard.add(reparar);
        } else {
            Boton falla = new Boton("Registrar falla de la conexión", Iconos.Glifo.FALLA, Boton.Variante.PELIGRO);
            falla.setAlinearIzquierda(true);
            falla.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            falla.addActionListener(e -> acciones.registrarFallaArista(a.id()));
            accionesCard.add(falla);
        }

        contenido.add(envolver(identidad));
        contenido.add(Box.createVerticalStrut(9));
        contenido.add(envolver(datos));
        contenido.add(Box.createVerticalStrut(9));
        contenido.add(envolver(extremos));
        contenido.add(Box.createVerticalStrut(9));
        contenido.add(envolver(accionesCard));
    }

    private JComponent enlaceNodo(Nodo n) {
        Boton b = new Boton(n.id() + "  ·  " + n.nombre(), Iconos.Glifo.NODO, Boton.Variante.FANTASMA);
        b.setAlinearIzquierda(true);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 31));
        b.setFont(Tema.fuente(Font.PLAIN, 11f));
        b.addActionListener(e -> acciones.seleccionar(Seleccion.nodo(n.id())));
        return b;
    }

    private String estadoNodo(Nodo n, boolean caido, boolean dispositivo, boolean servido, boolean alcanzado) {
        if (caido) return "FUERA DE SERVICIO";
        if (dispositivo) {
            if (servido) return "CON SERVICIO";
            if (analisis != null && analisis.afectados().contains(n.id())) return "AFECTADO";
            return "SIN SERVICIO";
        }
        return alcanzado ? "OPERATIVO" : "SIN SUMINISTRO";
    }

    private Color colorEstadoNodo(Nodo n, boolean caido, boolean dispositivo, boolean servido, boolean alcanzado) {
        if (caido) return Tema.PELIGRO;
        if (dispositivo) {
            if (servido) return Tema.EXITO;
            if (analisis != null && analisis.afectados().contains(n.id())) return Tema.ADVERTENCIA;
            return Tema.PELIGRO;
        }
        return alcanzado ? Tema.EXITO : Tema.PELIGRO;
    }

    private String presion(String id) {
        if (analisis == null) return "—";
        double p = analisis.presion(id);
        return Double.isFinite(p) ? Formato.num(p, 1) + " " + red.tipo().unidadCarga() : "Sin servicio";
    }

    private Tarjeta tarjeta(Color acento) {
        Tarjeta t = new Tarjeta();
        t.setFondo(Tema.SUPERFICIE);
        t.setAcento(acento);
        t.setLayout(new PilaLayout());
        return t;
    }

    private JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fuente(Font.BOLD, 8.8f));
        l.setForeground(Tema.TEXTO_TENUE);
        return l;
    }

    private JLabel texto(String s, Color c, float tam) {
        return new TextoHtml(s, tam, c);
    }

    private JComponent filaDato(String etiqueta, String valor, Color color) {
        JPanel fila = new JPanel(new BorderLayout(10, 0));
        fila.setOpaque(false);
        fila.setBorder(new EmptyBorder(3, 0, 3, 0));
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 23));
        JLabel e = new JLabel(etiqueta);
        e.setFont(Tema.fuente(Font.PLAIN, 10.3f));
        e.setForeground(Tema.TEXTO_TENUE);
        JLabel v = new JLabel(valor);
        v.setFont(Tema.fuente(Font.BOLD, 10.3f));
        v.setForeground(color);
        v.setHorizontalAlignment(SwingConstants.RIGHT);
        fila.add(e, BorderLayout.WEST);
        fila.add(v, BorderLayout.EAST);
        return fila;
    }

    private JComponent vacio(String texto) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel l = texto(texto, Tema.TEXTO_TENUE, 11f);
        p.add(l, BorderLayout.NORTH);
        return p;
    }

    private JComponent envolver(JComponent c) {
        JPanel w = new JPanel(new BorderLayout()) {
            @Override public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        w.setOpaque(false);
        w.add(c, BorderLayout.CENTER);
        return w;
    }

    private final class FilaConexion extends JComponent {
        private final Arista arista;
        private final String vecino;
        private boolean hover;

        FilaConexion(Arista arista, String vecino) {
            this.arista = arista;
            this.vecino = vecino;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(200, 32));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { acciones.seleccionar(Seleccion.arista(arista.id())); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (hover) {
                g2.setColor(Tema.alfa(Tema.SUPERFICIE_3, 170));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 7, 7);
            }
            boolean caida = !red.escenario().aristaOperativa(arista.id());
            g2.setColor(caida ? Tema.PELIGRO : Tema.DISTRIBUCION);
            g2.fillOval(3, getHeight() / 2 - 3, 6, 6);
            g2.setFont(Tema.mono(9.2f));
            g2.setColor(caida ? Tema.PELIGRO : Tema.TEXTO_TENUE);
            g2.drawString(arista.id(), 15, 13);
            g2.setFont(Tema.fuente(Font.PLAIN, 9.8f));
            g2.setColor(Tema.TEXTO_MEDIO);
            String n = red.grafo().existeNodo(vecino) ? red.grafo().nodo(vecino).nombre() : vecino;
            g2.drawString(Formato.recortar(n, g2.getFontMetrics(), getWidth() - 74), 15, 25);
            g2.setFont(Tema.mono(8.2f));
            g2.setColor(Tema.TEXTO_TENUE);
            String cap = arista.capacidad() <= 0 ? "∞" : Formato.num(arista.capacidad());
            g2.drawString(cap, getWidth() - 44, 13);
            g2.dispose();
        }
    }

    private static final class BotonIconoNodo extends JComponent {
        private final Nodo nodo;
        private final TipoRed tipoRed;
        private final Color color;
        BotonIconoNodo(Nodo nodo, TipoRed tipoRed, Color color) {
            this.nodo = nodo; this.tipoRed = tipoRed; this.color = color;
            setPreferredSize(new Dimension(52, 52));
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.alfa(color, 25));
            g2.fillRoundRect(2, 2, 46, 46, 14, 14);
            g2.setColor(Tema.alfa(color, 75));
            g2.drawRoundRect(2, 2, 45, 45, 14, 14);
            Iconos.nodo(g2, nodo, tipoRed, 25, 25, 26, color);
            g2.dispose();
        }
    }
}

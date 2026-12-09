package redes.ui.vista;

import redes.algoritmos.FlujoCapacidad;
import redes.algoritmos.PlanReparacion;
import redes.algoritmos.Vulnerabilidad;
import redes.modelo.Nodo;
import redes.modelo.Red;
import redes.ui.*;
import redes.ui.componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/** Centro de análisis: cinco pestañas con los resultados reales de los algoritmos. */
public final class DialogoAnalisis extends DialogoBase {
    private enum FiltroPlan {
        TODOS("Todos"), NODOS("Nodos"), CONEXIONES("Conexiones");

        private final String etiqueta;

        FiltroPlan(String etiqueta) { this.etiqueta = etiqueta; }

        String etiqueta() { return etiqueta; }
    }

    private final Consumer<Seleccion> alSeleccionar;
    private final CardLayout cartas = new CardLayout();
    private final JPanel panelCartas = new JPanel(cartas);
    private final Map<PestanaAnalisis, Boton> botones = new EnumMap<>(PestanaAnalisis.class);
    private final Map<PestanaAnalisis, Vista> vistas = new EnumMap<>(PestanaAnalisis.class);
    private final JLabel contexto = new JLabel(" ");
    private Red red;
    private AnalisisRed analisis;

    public DialogoAnalisis(Window owner, Red red, AnalisisRed analisis, Consumer<Seleccion> alSeleccionar) {
        super(owner, "Centro de análisis", "Resultados de los algoritmos sobre el escenario vigente", false, 970, 660);
        this.red = red;
        this.analisis = analisis;
        this.alSeleccionar = alSeleccionar;

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setOpaque(false);

        JPanel superior = new JPanel(new BorderLayout(12, 0));
        superior.setOpaque(false);
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        tabs.setOpaque(false);
        for (PestanaAnalisis p : PestanaAnalisis.values()) {
            Boton b = new Boton(p.etiqueta(), null, Boton.Variante.FANTASMA);
            b.setCompacto(true);
            b.setFont(Tema.fuente(Font.BOLD, 10.5f));
            b.addActionListener(e -> mostrar(p));
            botones.put(p, b);
            tabs.add(b);
        }
        superior.add(tabs, BorderLayout.CENTER);
        contexto.setFont(Tema.fuente(Font.PLAIN, 9.5f));
        contexto.setForeground(Tema.TEXTO_TENUE);
        contexto.setHorizontalAlignment(SwingConstants.RIGHT);
        superior.add(contexto, BorderLayout.EAST);
        raiz.add(superior, BorderLayout.NORTH);

        panelCartas.setOpaque(false);
        for (PestanaAnalisis p : PestanaAnalisis.values()) {
            Vista v = new Vista(p);
            vistas.put(p, v);
            panelCartas.add(v, p.name());
        }
        raiz.add(panelCartas, BorderLayout.CENTER);
        contenido().add(raiz, BorderLayout.CENTER);

        Boton cerrar = new Boton("Cerrar", null, Boton.Variante.FANTASMA);
        cerrar.addActionListener(e -> cerrar());
        pie().add(cerrar);
        pie().add(new JLabel("  "));
        Boton ok = new Boton("Volver al mapa", Iconos.Glifo.RED, Boton.Variante.PRIMARIO);
        ok.addActionListener(e -> cerrar());
        pie().add(ok);

        actualizar(red, analisis);
        mostrar(PestanaAnalisis.SERVICIO);
    }

    public void actualizar(Red red, AnalisisRed analisis) {
        this.red = red;
        this.analisis = analisis;
        if (red == null || analisis == null) {
            contexto.setText("Sin red cargada");
            return;
        }
        contexto.setText(red.nombre() + "  ·  " + red.tipo() + "  ·  "
                + red.escenario().totalFallas() + " fallas activas");
        for (Vista v : vistas.values()) v.actualizar();
    }

    public void mostrar(PestanaAnalisis pestana) {
        PestanaAnalisis p = pestana == null ? PestanaAnalisis.SERVICIO : pestana;
        cartas.show(panelCartas, p.name());
        for (var e : botones.entrySet()) e.getValue().setActivo(e.getKey() == p);
        revalidate();
        repaint();
    }

    private final class Vista extends JPanel {
        private final PestanaAnalisis pestana;
        private final Kpi k1 = new Kpi();
        private final Kpi k2 = new Kpi();
        private final Kpi k3 = new Kpi();
        private final Kpi k4 = new Kpi();
        private final TablaOscura tabla;
        private final JLabel criterio = new JLabel(" ");
        private final JLabel nota = new JLabel(" ");
        private final List<Seleccion> selecciones = new ArrayList<>();
        private final JLabel desglosePlan = new JLabel(" ");
        private final Map<FiltroPlan, Boton> botonesFiltro = new EnumMap<>(FiltroPlan.class);
        private FiltroPlan filtroPlan = FiltroPlan.TODOS;

        Vista(PestanaAnalisis pestana) {
            this.pestana = pestana;
            setOpaque(false);
            setLayout(new BorderLayout(0, 10));

            JPanel kpis = new JPanel(new GridLayout(1, 4, 9, 0));
            kpis.setOpaque(false);
            kpis.add(k1); kpis.add(k2); kpis.add(k3); kpis.add(k4);
            kpis.setPreferredSize(new Dimension(0, 78));

            JPanel norte = new JPanel(new BorderLayout(0, 7));
            norte.setOpaque(false);
            norte.add(kpis, BorderLayout.NORTH);
            if (pestana == PestanaAnalisis.PLAN) {
                JPanel planCabecera = new JPanel(new BorderLayout(0, 6));
                planCabecera.setOpaque(false);

                JPanel lineaCriterio = new JPanel(new BorderLayout(12, 0));
                lineaCriterio.setOpaque(false);
                criterio.setText("Orden real: mayor cantidad de dispositivos restablecidos → menor costo → ID");
                criterio.setFont(Tema.fuente(Font.PLAIN, 9.8f));
                criterio.setForeground(Tema.TEXTO_MEDIO);
                criterio.setBorder(new EmptyBorder(0, 2, 0, 2));
                lineaCriterio.add(criterio, BorderLayout.CENTER);
                desglosePlan.setFont(Tema.fuente(Font.PLAIN, 9.8f));
                desglosePlan.setForeground(Tema.TEXTO_TENUE);
                desglosePlan.setHorizontalAlignment(SwingConstants.RIGHT);
                desglosePlan.setBorder(new EmptyBorder(0, 2, 0, 2));
                lineaCriterio.add(desglosePlan, BorderLayout.EAST);
                planCabecera.add(lineaCriterio, BorderLayout.NORTH);

                JPanel filtroFila = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
                filtroFila.setOpaque(false);
                JLabel etiquetaFiltro = new JLabel("MOSTRAR");
                etiquetaFiltro.setFont(Tema.fuente(Font.BOLD, 8.5f));
                etiquetaFiltro.setForeground(Tema.TEXTO_TENUE);
                filtroFila.add(etiquetaFiltro);
                for (FiltroPlan f : FiltroPlan.values()) {
                    Boton b = new Boton(f.etiqueta(), null, Boton.Variante.FANTASMA);
                    b.setCompacto(true);
                    b.setFont(Tema.fuente(Font.BOLD, 10.5f));
                    b.setActivo(f == filtroPlan);
                    b.addActionListener(e -> {
                        if (filtroPlan == f) return;
                        filtroPlan = f;
                        actualizarBotonesFiltro();
                        actualizarPlan();
                    });
                    botonesFiltro.put(f, b);
                    filtroFila.add(b);
                }
                planCabecera.add(filtroFila, BorderLayout.SOUTH);
                norte.add(planCabecera, BorderLayout.SOUTH);
            }
            add(norte, BorderLayout.NORTH);

            String[] columnas = switch (pestana) {
                case SERVICIO -> new String[]{"ID", "Dispositivo", "Demanda", "Presión", "Estado", "Entregado"};
                case AFECTADOS -> new String[]{"ID", "Dispositivo", "Demanda", "Motivo", "Servicio de diseño"};
                case PLAN -> new String[]{"#", "Componente", "Categoría", "Afectación", "Costo", "Restablece"};
                case VULNERABILIDAD -> new String[]{"Severidad", "Clase", "Componente", "Descripción", "Aislados", "% usuarios"};
                case CAPACIDAD -> new String[]{"ID", "Dispositivo", "Demanda", "Entregado", "Déficit", "Cobertura"};
            };
            tabla = new TablaOscura(columnas);
            tabla.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
            switch (pestana) {
                case SERVICIO -> tabla.anchos(55, 200, 85, 95, 100, 95);
                case AFECTADOS -> tabla.anchos(55, 200, 85, 330, 130);
                case PLAN -> tabla.anchos(40, 100, 95, 125, 75, 430);
                case VULNERABILIDAD -> tabla.anchos(95, 110, 95, 300, 65, 75);
                case CAPACIDAD -> tabla.anchos(55, 200, 85, 95, 80, 90);
            }
            JPanel caja = new JPanel(new BorderLayout());
            caja.setBackground(Tema.SUPERFICIE);
            caja.setBorder(BorderFactory.createLineBorder(Tema.BORDE_SUAVE));
            caja.add(tabla.enScroll(), BorderLayout.CENTER);
            add(caja, BorderLayout.CENTER);

            nota.setFont(Tema.fuente(Font.PLAIN, 9.5f));
            nota.setForeground(Tema.TEXTO_TENUE);
            nota.setBorder(new EmptyBorder(0, 2, 0, 2));
            add(nota, BorderLayout.SOUTH);

            tabla.getSelectionModel().addListSelectionListener(e -> {
                if (e.getValueIsAdjusting()) return;
                int fila = tabla.getSelectedRow();
                if (fila >= 0 && fila < selecciones.size() && alSeleccionar != null)
                    alSeleccionar.accept(selecciones.get(fila));
            });
        }

        void actualizar() {
            selecciones.clear();
            tabla.clearSelection();
            if (red == null || analisis == null) {
                k1.set("—", "Sin red", Tema.TEXTO_TENUE); k2.set("—", "", Tema.TEXTO_TENUE);
                k3.set("—", "", Tema.TEXTO_TENUE); k4.set("—", "", Tema.TEXTO_TENUE);
                if (pestana == PestanaAnalisis.PLAN) desglosePlan.setText("Plan completo: —");
                tabla.vaciar();
                nota.setText("Carga una red para ejecutar el análisis.");
                return;
            }
            switch (pestana) {
                case SERVICIO -> actualizarServicio();
                case AFECTADOS -> actualizarAfectados();
                case PLAN -> actualizarPlan();
                case VULNERABILIDAD -> actualizarVulnerabilidad();
                case CAPACIDAD -> actualizarCapacidad();
            }
        }

        private void actualizarServicio() {
            List<Nodo> dispositivos = red.dispositivos();
            int con = analisis.servidos().size();
            int total = dispositivos.size();
            double min = dispositivos.stream().filter(d -> analisis.servido(d.id()))
                    .mapToDouble(d -> analisis.presion(d.id())).filter(Double::isFinite).min().orElse(Double.NaN);
            k1.set(Formato.porcentaje(analisis.cobertura()), "Cobertura actual", Tema.ACENTO);
            k2.set(con + " / " + total, "Dispositivos con servicio", Tema.EXITO);
            k3.set(String.valueOf(analisis.afectados().size()), "Dispositivos afectados", Tema.PELIGRO);
            k4.set(Double.isFinite(min) ? Formato.num(min, 1) + " " + red.tipo().unidadCarga() : "—",
                    "Presión mínima servida", Tema.ADVERTENCIA);
            List<Object[]> filas = new ArrayList<>();
            List<Nodo> orden = new ArrayList<>(dispositivos);
            orden.sort(Comparator.comparing(Nodo::id));
            for (Nodo d : orden) {
                boolean servido = analisis.servido(d.id());
                double p = analisis.presion(d.id());
                FlujoCapacidad.Entrega e = analisis.entrega(d.id());
                filas.add(new Object[]{
                        new TablaOscura.Celda(d.id(), Tema.TEXTO_TENUE),
                        new TablaOscura.Celda(d.nombre()),
                        new TablaOscura.Celda(Formato.num(d.consumo()) + " " + red.tipo().unidadFlujo(), Tema.TEXTO_MEDIO),
                        new TablaOscura.Celda(Double.isFinite(p) ? Formato.num(p, 1) + " " + red.tipo().unidadCarga() : "—",
                                Double.isFinite(p) ? Tema.EXITO : Tema.PELIGRO),
                        new TablaOscura.Celda(servido ? "Con servicio" : "Sin servicio",
                                servido ? Tema.EXITO : Tema.PELIGRO, servido, SwingConstants.LEFT),
                        new TablaOscura.Celda(e == null ? "—" : Formato.num(e.entregado()) + " " + red.tipo().unidadFlujo(),
                                e == null ? Tema.TEXTO_TENUE : Tema.TEXTO_MEDIO)
                });
                selecciones.add(Seleccion.nodo(d.id()));
            }
            tabla.filas(filas);
            nota.setText("Presión calculada con Servicio (Dijkstra multi-fuente). La entrega proviene de FlujoCapacidad. "
                    + "Selecciona una fila para ubicar el nodo en el mapa.");
        }

        private void actualizarAfectados() {
            int afectados = analisis.afectados().size();
            k1.set(String.valueOf(afectados), "Dispositivos afectados", afectados > 0 ? Tema.PELIGRO : Tema.EXITO);
            k2.set(Formato.num(analisis.demandaAfectada()) + " " + red.tipo().unidadFlujo(), "Demanda afectada", Tema.ADVERTENCIA);
            double pct = analisis.demandaTotal() <= 0 ? 0 : analisis.demandaAfectada() / analisis.demandaTotal();
            k3.set(Formato.porcentaje(pct), "Porcentaje de demanda", pct > 0.5 ? Tema.PELIGRO : Tema.ADVERTENCIA);
            k4.set(String.valueOf(red.escenario().totalFallas()), "Fallas activas", Tema.PELIGRO);
            List<Object[]> filas = new ArrayList<>();
            for (String id : analisis.afectados()) {
                Nodo d = red.grafo().nodo(id);
                boolean averiado = !red.escenario().nodoOperativo(id);
                filas.add(new Object[]{
                        new TablaOscura.Celda(id, Tema.TEXTO_TENUE),
                        new TablaOscura.Celda(d.nombre()),
                        new TablaOscura.Celda(Formato.num(d.consumo()) + " " + red.tipo().unidadFlujo(), Tema.TEXTO_MEDIO),
                        new TablaOscura.Celda(analisis.motivoAfectacion(red, id), averiado ? Tema.PELIGRO : Tema.ADVERTENCIA),
                        new TablaOscura.Celda(analisis.servidosBase().contains(id) ? "Recibía servicio" : "Ya estaba fuera",
                                Tema.TEXTO_TENUE)
                });
                selecciones.add(Seleccion.nodo(id));
            }
            tabla.filas(filas);
            nota.setText(afectados == 0 ? "No hay dispositivos afectados con el escenario actual."
                    : "Afectado = dispositivo que recibía servicio sin fallas y ya no lo recibe. Selecciona una fila para ubicarlo.");
        }

        private void actualizarPlan() {
            List<PlanReparacion.Paso> plan = analisis.plan();
            k1.set(String.valueOf(red.escenario().totalFallas()), "Fallas pendientes", Tema.PELIGRO);
            k2.set(String.valueOf(plan.size()), "Pasos del plan", Tema.ACENTO);
            PlanReparacion.Paso primero = plan.isEmpty() ? null : plan.get(0);
            k3.set(primero == null ? "—" : primero.id(), "Prioridad inmediata", Tema.ADVERTENCIA);
            k4.set(primero == null ? "—" : Formato.num(primero.costo()), "Costo del primer paso", Tema.TEXTO_MEDIO);

            long conexiones = plan.stream().filter(p -> esConexion(p)).count();
            long nodos = plan.size() - conexiones;
            desglosePlan.setText("Plan completo: " + plural(conexiones, "conexión", "conexiones")
                    + " · " + plural(nodos, "nodo", "nodos"));
            actualizarBotonesFiltro();

            tabla.clearSelection();
            selecciones.clear();
            List<Object[]> filas = new ArrayList<>();
            for (PlanReparacion.Paso p : plan) {
                boolean conexion = esConexion(p);
                if (filtroPlan == FiltroPlan.NODOS && conexion) continue;
                if (filtroPlan == FiltroPlan.CONEXIONES && !conexion) continue;
                int restablecidos = p.restablecidos().size();
                String afectacion = restablecidos == 0 ? "Solo redundancia"
                        : restablecidos + (restablecidos == 1 ? " dispositivo" : " dispositivos");
                String restablece = p.restablecidos().isEmpty() ? "—"
                        : String.join(", ", p.restablecidos());
                filas.add(new Object[]{
                        new TablaOscura.Celda(String.valueOf(p.orden()), Tema.TEXTO_TENUE, false, SwingConstants.RIGHT),
                        new TablaOscura.Celda(p.id(), Tema.ACENTO, true, SwingConstants.LEFT),
                        new TablaOscura.Celda(conexion ? "Conexión" : "Nodo", Tema.TEXTO_TENUE),
                        new TablaOscura.Celda(afectacion, restablecidos == 0 ? Tema.TEXTO_TENUE : Tema.EXITO),
                        new TablaOscura.Celda(Formato.num(p.costo()), Tema.TEXTO_MEDIO, false, SwingConstants.RIGHT),
                        new TablaOscura.Celda(restablece, p.restablecidos().isEmpty() ? Tema.TEXTO_TENUE : Tema.TEXTO_MEDIO)
                });
                selecciones.add(conexion ? Seleccion.arista(p.id()) : Seleccion.nodo(p.id()));
            }
            tabla.filas(filas);
            if (plan.isEmpty()) {
                nota.setText("No hay fallas pendientes: el plan de reparación está vacío.");
            } else if (filas.isEmpty()) {
                nota.setText(filtroPlan == FiltroPlan.NODOS
                        ? "No hay nodos averiados en el plan."
                        : "No hay conexiones averiadas en el plan.");
            } else {
                nota.setText("PlanReparacion recalcula cada ronda: beneficio inmediato, luego menor costo y, por último, ID. "
                        + "No garantiza el óptimo global. Selecciona una fila para centrar el componente en el mapa.");
            }
        }

        private void actualizarBotonesFiltro() {
            for (var e : botonesFiltro.entrySet()) e.getValue().setActivo(e.getKey() == filtroPlan);
        }

        private static boolean esConexion(PlanReparacion.Paso p) {
            return "ARISTA".equalsIgnoreCase(p.tipo());
        }

        private static String plural(long n, String singular, String plural) {
            return n + " " + (n == 1 ? singular : plural);
        }

        private void actualizarVulnerabilidad() {
            List<Vulnerabilidad.Hallazgo> hs = analisis.vulnerabilidades();
            long puentes = hs.stream().filter(h -> h.clase() == Vulnerabilidad.Clase.PUENTE).count();
            long articulaciones = hs.stream().filter(h -> h.clase() == Vulnerabilidad.Clase.ARTICULACION).count();
            long criticos = hs.stream().filter(h -> !h.aislados().isEmpty()).count();
            int max = hs.stream().mapToInt(h -> h.aislados().size()).max().orElse(0);
            k1.set(String.valueOf(puentes), "Puentes detectados", Tema.ADVERTENCIA);
            k2.set(String.valueOf(articulaciones), "Puntos de articulación", Tema.VIOLETA);
            k3.set(String.valueOf(criticos), "Hallazgos con impacto", Tema.PELIGRO);
            k4.set(String.valueOf(max), "Máximo de aislados", Tema.TEXTO_MEDIO);
            List<Object[]> filas = new ArrayList<>();
            for (Vulnerabilidad.Hallazgo h : hs) {
                Color color = h.porcentaje() >= 50 ? Tema.PELIGRO : h.porcentaje() >= 25 ? Tema.ADVERTENCIA : Tema.TEXTO_TENUE;
                String sev = h.porcentaje() >= 50 ? "CRÍTICO" : h.porcentaje() >= 25 ? "ALTO"
                        : h.aislados().isEmpty() ? "RESPALDO" : "MEDIO";
                filas.add(new Object[]{
                        new TablaOscura.Celda(sev, color, true, SwingConstants.LEFT),
                        new TablaOscura.Celda(Formato.titulo(h.clase().name()), Tema.TEXTO_TENUE),
                        new TablaOscura.Celda(h.id(), Tema.ACENTO, true, SwingConstants.LEFT),
                        new TablaOscura.Celda(h.descripcion(), Tema.TEXTO_MEDIO),
                        new TablaOscura.Celda(String.valueOf(h.aislados().size()), color, false, SwingConstants.RIGHT),
                        new TablaOscura.Celda(Formato.num(h.porcentaje()) + "%", color, false, SwingConstants.RIGHT)
                });
                selecciones.add(h.clase() == Vulnerabilidad.Clase.PUENTE
                        ? Seleccion.arista(h.id()) : Seleccion.nodo(h.id()));
            }
            tabla.filas(filas);
            nota.setText("Tarjan sobre el diseño sin fallas; el impacto se mide con Servicio. «Respaldo» = estructura crítica sin pérdida real.");
        }

        private void actualizarCapacidad() {
            double demanda = analisis.demandaConectada();
            double entregado = analisis.entregadoTotal();
            double deficit = analisis.deficitTotal();
            k1.set(Formato.num(entregado) + " " + red.tipo().unidadFlujo(), "Flujo entregado", Tema.EXITO);
            k2.set(Formato.num(demanda) + " " + red.tipo().unidadFlujo(), "Demanda conectada", Tema.TEXTO_MEDIO);
            k3.set(Formato.num(deficit) + " " + red.tipo().unidadFlujo(), "Déficit de capacidad", deficit > 0 ? Tema.PELIGRO : Tema.EXITO);
            k4.set(Formato.porcentaje(analisis.coberturaDemanda()), "Cobertura de demanda", Tema.ACENTO);
            List<Object[]> filas = new ArrayList<>();
            List<Nodo> orden = new ArrayList<>(red.dispositivos());
            orden.sort(Comparator.comparing(Nodo::id));
            for (Nodo d : orden) {
                FlujoCapacidad.Entrega e = analisis.entrega(d.id());
                double pct = e == null || e.demanda() <= 0 ? 0 : e.entregado() / e.demanda();
                Color color = e == null ? Tema.PELIGRO : pct >= 0.999 ? Tema.EXITO : pct > 0 ? Tema.ADVERTENCIA : Tema.PELIGRO;
                filas.add(new Object[]{
                        new TablaOscura.Celda(d.id(), Tema.TEXTO_TENUE),
                        new TablaOscura.Celda(d.nombre()),
                        new TablaOscura.Celda(Formato.num(d.consumo()) + " " + red.tipo().unidadFlujo(), Tema.TEXTO_MEDIO),
                        new TablaOscura.Celda(e == null ? "—" : Formato.num(e.entregado()) + " " + red.tipo().unidadFlujo(), color),
                        new TablaOscura.Celda(e == null ? "—" : Formato.num(e.deficit()) + " " + red.tipo().unidadFlujo(),
                                e != null && e.deficit() > 1e-6 ? Tema.ADVERTENCIA : Tema.TEXTO_TENUE),
                        new TablaOscura.Celda(e == null ? "Sin servicio" : Formato.porcentaje(pct), color)
                });
                selecciones.add(Seleccion.nodo(d.id()));
            }
            tabla.filas(filas);
            nota.setText("Edmonds–Karp respeta capacidades de aristas y nodos y la demanda de cada dispositivo conectado.");
        }
    }

    private static final class Kpi extends JComponent {
        private String valor = "—";
        private String detalle = "";
        private Color acento = Tema.ACENTO;

        Kpi() { setOpaque(false); }

        void set(String valor, String detalle, Color acento) {
            this.valor = valor;
            this.detalle = detalle;
            this.acento = acento;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Tema.SUPERFICIE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(Tema.BORDE_SUAVE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(Tema.alfa(acento, 200));
            g2.fillRoundRect(12, 12, 3, 12, 3, 3);
            g2.setFont(Tema.fuente(Font.PLAIN, 8.5f));
            g2.setColor(Tema.TEXTO_TENUE);
            g2.drawString(detalle, 23, 21);
            g2.setFont(Tema.fuente(Font.BOLD, 19f));
            g2.setColor(Tema.TEXTO);
            String rec = Formato.recortar(valor, g2.getFontMetrics(), getWidth() - 28);
            g2.drawString(rec, 12, 56);
            g2.dispose();
        }
    }

}

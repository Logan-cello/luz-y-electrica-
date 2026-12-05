package redes.ui.vista;

import redes.modelo.Arista;
import redes.modelo.Nodo;
import redes.modelo.Red;
import redes.modelo.TipoNodo;
import redes.ui.*;
import redes.ui.componentes.Boton;
import redes.ui.componentes.Iconos;
import redes.ui.componentes.Tarjeta;
import redes.ui.layout.DisposicionGrafo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;

/** Mapa interactivo del grafo real: zoom, pan, arrastre, selección, tooltips y modos visuales. */
public final class PanelMapa extends JPanel {
    public interface Escucha {
        void seleccion(Seleccion seleccion);
        void vistaCambiada(ModoVista modo, double zoom);
    }

    private record ItemLeyenda(String texto, Color color, boolean linea, String glifo) { }

    private Red red;
    private AnalisisRed analisis;
    private final Map<String, Point2D.Double> posiciones = new LinkedHashMap<>();
    private final Map<String, Point2D.Double> destinos = new LinkedHashMap<>();
    private final Map<String, Point2D.Double> origenTransicion = new LinkedHashMap<>();
    private long transicionInicio;
    private static final long TRANSICION_MS = 420;

    private double escala = 1;
    private double offX;
    private double offY;
    private boolean autoAjuste = true;
    private boolean vistaPendiente = true;
    private boolean animaciones = true;
    private boolean etiquetas = true;
    private ModoVista modo = ModoVista.GENERAL;
    private Seleccion seleccion = Seleccion.VACIA;

    private Point mouse;
    private String nodoHover;
    private String aristaHover;
    private String nodoArrastrado;
    private Point puntoPresion;
    private double panOffX, panOffY;
    private boolean moviendoNodo;
    private boolean moviendoMapa;
    private boolean huboArrastre;
    private double ultimoX, ultimoY;

    private boolean cargando;
    private String mensajeCarga = "";
    private Escucha escucha;

    private final Tarjeta barraModos;
    private final Map<ModoVista, Boton> botonesModo = new EnumMap<>(ModoVista.class);
    private final Boton reorganizar;
    private final Tarjeta barraZoom;
    private final JLabel etiquetaZoom;
    private final javax.swing.Timer animador;
    private double pulso;

    public PanelMapa() {
        setOpaque(true);
        setBackground(Tema.FONDO_2);
        setLayout(null);
        setFocusable(true);
        setToolTipText(null);

        barraModos = new Tarjeta(new FlowLayout(FlowLayout.LEFT, 2, 0));
        barraModos.setFondo(Tema.alfa(Tema.SUPERFICIE, 242));
        barraModos.setBorde(Tema.alfa(Tema.BORDE, 170));
        barraModos.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        for (ModoVista m : ModoVista.values()) {
            Boton b = new Boton(m.etiqueta(), null, Boton.Variante.FANTASMA);
            b.setCompacto(true);
            b.setFont(Tema.fuente(Font.BOLD, 10.5f));
            b.setToolTipText(m.descripcion());
            b.addActionListener(e -> cambiarModoDesdeUi(m));
            botonesModo.put(m, b);
            barraModos.add(b);
        }
        add(barraModos);

        reorganizar = new Boton(Iconos.Glifo.REORGANIZAR, Boton.Variante.OSCURO);
        reorganizar.setToolTipText("Reorganizar el mapa (R)");
        reorganizar.addActionListener(e -> reorganizar());
        add(reorganizar);

        barraZoom = new Tarjeta(new GridLayout(4, 1, 0, 2));
        barraZoom.setFondo(Tema.alfa(Tema.SUPERFICIE, 242));
        barraZoom.setBorde(Tema.alfa(Tema.BORDE, 170));
        barraZoom.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        etiquetaZoom = new JLabel("100%", SwingConstants.CENTER);
        etiquetaZoom.setFont(Tema.mono(9f));
        etiquetaZoom.setForeground(Tema.TEXTO_TENUE);
        Boton mas = new Boton(Iconos.Glifo.ZOOM_MAS, Boton.Variante.FANTASMA);
        Boton menos = new Boton(Iconos.Glifo.ZOOM_MENOS, Boton.Variante.FANTASMA);
        Boton ajustar = new Boton(Iconos.Glifo.AJUSTAR, Boton.Variante.FANTASMA);
        mas.setToolTipText("Acercar (+)"); menos.setToolTipText("Alejar (−)"); ajustar.setToolTipText("Ajustar a la vista (0)");
        mas.addActionListener(e -> zoomCentro(1.18));
        menos.addActionListener(e -> zoomCentro(1 / 1.18));
        ajustar.addActionListener(e -> ajustarVista());
        barraZoom.add(etiquetaZoom);
        barraZoom.add(mas);
        barraZoom.add(menos);
        barraZoom.add(ajustar);
        add(barraZoom);
        actualizarBotonesModo();

        ManejadorRaton raton = new ManejadorRaton();
        addMouseListener(raton);
        addMouseMotionListener(raton);
        addMouseWheelListener(raton);

        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_0, 0), "ajustar");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0), "mas");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, 0), "mas");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, 0), "menos");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, 0), "menos");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "reorganizar");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "limpiar");
        getActionMap().put("ajustar", accion(this::ajustarVista));
        getActionMap().put("mas", accion(() -> zoomCentro(1.18)));
        getActionMap().put("menos", accion(() -> zoomCentro(1 / 1.18)));
        getActionMap().put("reorganizar", accion(this::reorganizar));
        getActionMap().put("limpiar", accion(() -> cambiarSeleccion(Seleccion.VACIA)));

        animador = new javax.swing.Timer(40, e -> {
            if (!isShowing()) return;
            pulso = (System.currentTimeMillis() % 2600) / 2600.0;
            boolean transicion = transicionInicio > 0;
            if (transicion) avanzarTransicion();
            if (animaciones || transicion) repaint();
        });
        animador.start();

        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                if (autoAjuste && !posiciones.isEmpty()) ajustarVista();
                revalidate();
            }
        });
    }

    private static AbstractAction accion(Runnable r) {
        return new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { r.run(); }
        };
    }

    public void setEscucha(Escucha escucha) { this.escucha = escucha; }

    public void setRed(Red red, AnalisisRed analisis) {
        boolean distinta = this.red != red;
        this.red = red;
        this.analisis = analisis;
        if (red == null) {
            posiciones.clear();
            destinos.clear();
            origenTransicion.clear();
            transicionInicio = 0;
            seleccion = Seleccion.VACIA;
            repaint();
            return;
        }
        if (distinta) {
            posiciones.clear();
            destinos.clear();
            origenTransicion.clear();
            transicionInicio = 0;
            seleccion = Seleccion.VACIA;
            autoAjuste = true;
            vistaPendiente = true;
        }
        sincronizarPosiciones();
        repaint();
    }

    public void setAnalisis(AnalisisRed analisis) {
        this.analisis = analisis;
        repaint();
    }

    public void setSeleccionExterna(Seleccion s, boolean centrar) {
        this.seleccion = s == null ? Seleccion.VACIA : s;
        if (centrar && !this.seleccion.vacia()) {
            if (this.seleccion.tipo() == Seleccion.Tipo.NODO) centrarEnNodo(this.seleccion.id());
            else centrarEnArista(this.seleccion.id());
        }
        repaint();
    }

    public Seleccion seleccion() { return seleccion; }

    public void setModo(ModoVista modo) {
        if (modo == null) return;
        this.modo = modo;
        actualizarBotonesModo();
        repaint();
        if (escucha != null) escucha.vistaCambiada(modo, escala);
    }

    public ModoVista modo() { return modo; }

    public void setCargando(boolean cargando, String mensaje) {
        this.cargando = cargando;
        this.mensajeCarga = mensaje == null ? "" : mensaje;
        repaint();
    }

    public void setAnimaciones(boolean animaciones) {
        this.animaciones = animaciones;
        if (!animaciones) {
            finalizarTransicion();
            repaint();
        }
    }

    public void setEtiquetas(boolean etiquetas) {
        this.etiquetas = etiquetas;
        repaint();
    }

    public void reorganizar() {
        if (red == null) return;
        Map<String, Point2D.Double> nuevo = DisposicionGrafo.calcular(red);
        if (posiciones.isEmpty()) {
            posiciones.putAll(nuevo);
            destinos.clear();
            autoAjuste = true;
            vistaPendiente = true;
            ajustarVista();
            repaint();
            return;
        }
        origenTransicion.clear();
        destinos.clear();
        for (var e : nuevo.entrySet()) {
            Point2D.Double actual = posiciones.get(e.getKey());
            if (actual != null) origenTransicion.put(e.getKey(), new Point2D.Double(actual.x, actual.y));
            destinos.put(e.getKey(), e.getValue());
        }
        transicionInicio = System.currentTimeMillis();
        if (!animaciones) finalizarTransicion();
        autoAjuste = true;
        ajustarVista();
        repaint();
    }

    public void ajustarVista() {
        if (getWidth() <= 0 || posiciones.isEmpty() && destinos.isEmpty()) return;
        Map<String, Point2D.Double> base = (!destinos.isEmpty() && transicionInicio > 0) ? destinos : posiciones;
        if (base.isEmpty()) return;
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (Point2D.Double p : base.values()) {
            minX = Math.min(minX, p.x); minY = Math.min(minY, p.y);
            maxX = Math.max(maxX, p.x); maxY = Math.max(maxY, p.y);
        }
        double ancho = Math.max(120, maxX - minX + 150);
        double alto = Math.max(100, maxY - minY + 150);
        double disponibleW = Math.max(200, getWidth() - 100);
        double disponibleH = Math.max(180, getHeight() - 170);
        escala = Math.max(0.30, Math.min(1.22, Math.min(disponibleW / ancho, disponibleH / alto)));
        offX = (getWidth() - (maxX - minX) * escala) / 2 - minX * escala;
        // Reserva visual para la leyenda inferior sin encoger demasiado el grafo.
        double giroLeyenda = Math.min(64, Math.max(28, getHeight() * 0.09));
        offY = (getHeight() - (maxY - minY) * escala) / 2 - minY * escala + 12 - giroLeyenda;
        autoAjuste = true;
        actualizarZoom();
        repaint();
    }

    public void centrarEnNodo(String id) {
        Point2D.Double mundo = posiciones.get(id);
        if (mundo == null) return;
        autoAjuste = false;
        offX = getWidth() / 2.0 - mundo.x * escala;
        offY = getHeight() / 2.0 - mundo.y * escala;
        repaint();
    }

    /** Centra el punto medio de una conexión; el plan también puede señalar aristas. */
    public void centrarEnArista(String id) {
        if (red == null || !red.grafo().existeArista(id)) return;
        Arista a = red.grafo().arista(id);
        Point2D.Double origen = posiciones.get(a.origen());
        Point2D.Double destino = posiciones.get(a.destino());
        if (origen == null || destino == null) return;
        autoAjuste = false;
        offX = getWidth() / 2.0 - ((origen.x + destino.x) / 2) * escala;
        offY = getHeight() / 2.0 - ((origen.y + destino.y) / 2) * escala;
        repaint();
    }

    private void cambiarModoDesdeUi(ModoVista m) {
        if (modo == m) return;
        modo = m;
        actualizarBotonesModo();
        repaint();
        if (escucha != null) escucha.vistaCambiada(m, escala);
    }

    private void actualizarBotonesModo() {
        for (var e : botonesModo.entrySet()) e.getValue().setActivo(e.getKey() == modo);
        revalidate();
        repaint();
    }

    private void actualizarZoom() {
        etiquetaZoom.setText(Math.round(escala * 100) + "%");
        if (escucha != null) escucha.vistaCambiada(modo, escala);
    }

    private void sincronizarPosiciones() {
        if (red == null) return;
        Set<String> ids = new LinkedHashSet<>();
        for (Nodo n : red.grafo().nodos()) ids.add(n.id());
        posiciones.keySet().retainAll(ids);
        if (posiciones.isEmpty()) {
            posiciones.putAll(DisposicionGrafo.calcular(red));
            return;
        }
        for (String id : ids) {
            if (posiciones.containsKey(id)) continue;
            Nodo nodo = red.grafo().nodo(id);
            double x = 0, y = 0;
            int n = 0;
            for (Arista a : red.grafo().incidentes(id)) {
                Point2D.Double p = posiciones.get(a.otroExtremo(id));
                if (p != null) { x += p.x; y += p.y; n++; }
            }
            if (n > 0) { x /= n; y /= n; } else { x = 0; y = 0; }
            double ang = (id.hashCode() % 360) * Math.PI / 180.0;
            double radio = n > 0 ? 145 : 0;
            posiciones.put(id, new Point2D.Double(x + Math.cos(ang) * radio, y + Math.sin(ang) * radio));
        }
    }

    private void avanzarTransicion() {
        double t = (System.currentTimeMillis() - transicionInicio) / (double) TRANSICION_MS;
        if (t >= 1) { finalizarTransicion(); return; }
        double e = t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
        for (var d : destinos.entrySet()) {
            Point2D.Double o = origenTransicion.get(d.getKey());
            if (o == null) { posiciones.put(d.getKey(), d.getValue()); continue; }
            posiciones.put(d.getKey(), new Point2D.Double(
                    o.x + (d.getValue().x - o.x) * e,
                    o.y + (d.getValue().y - o.y) * e));
        }
    }

    private void finalizarTransicion() {
        for (var d : destinos.entrySet()) posiciones.put(d.getKey(), d.getValue());
        destinos.clear();
        origenTransicion.clear();
        transicionInicio = 0;
        repaint();
    }

    private void cambiarSeleccion(Seleccion s) {
        if (s == null) s = Seleccion.VACIA;
        boolean igual = Objects.equals(seleccion.tipo(), s.tipo()) && Objects.equals(seleccion.id(), s.id());
        seleccion = s;
        repaint();
        if (!igual && escucha != null) escucha.seleccion(seleccion);
    }

    private double radioNodo() {
        return Math.max(17, Math.min(50, 30 * escala));
    }

    private Point2D.Double pantalla(Point2D.Double p) {
        return new Point2D.Double(p.x * escala + offX, p.y * escala + offY);
    }

    private Point2D.Double mundo(Point p) {
        return new Point2D.Double((p.x - offX) / escala, (p.y - offY) / escala);
    }

    private Point2D.Double pantalla(String id) {
        Point2D.Double p = posiciones.get(id);
        return p == null ? null : pantalla(p);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        pintarFondo(g2);
        if (vistaPendiente && getWidth() > 200 && !posiciones.isEmpty()) {
            vistaPendiente = false;
            ajustarVista();
        }
        if (red == null) {
            pintarVacio(g2);
            g2.dispose();
            return;
        }
        pintarHalosFuente(g2);
        for (Arista a : red.grafo().aristas()) pintarArista(g2, a);
        for (Nodo n : red.grafo().nodos()) pintarNodo(g2, n);
        pintarLeyenda(g2);
        g2.dispose();
    }

    @Override public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (red != null) pintarTooltip(g2);
        pintarCarga(g2);
        g2.dispose();
    }

    private void pintarFondo(Graphics2D g2) {
        int w = getWidth(), h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, new Color(0x0A1421), w, h, new Color(0x0B1928)));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(255, 255, 255, 7));
        int paso = 28;
        for (int x = 14; x < w; x += paso)
            for (int y = 14; y < h; y += paso) g2.fillOval(x, y, 1, 1);

        g2.setPaint(new RadialGradientPaint(new Point2D.Double(w * 0.5, h * 0.42),
                (float) (Math.max(w, h) * 0.7), new float[]{0f, 1f},
                new Color[]{new Color(20, 55, 82, 24), new Color(0, 0, 0, 0)}));
        g2.fillRect(0, 0, w, h);
    }

    private void pintarVacio(Graphics2D g2) {
        int cx = getWidth() / 2, cy = getHeight() / 2 - 30;
        g2.setColor(Tema.alfa(Tema.ACENTO, 40));
        g2.fillOval(cx - 42, cy - 42, 84, 84);
        g2.setColor(Tema.alfa(Tema.ACENTO, 150));
        Iconos.dibujar(g2, Iconos.Glifo.RED, cx - 26, cy - 26, 52, Tema.ACENTO);
        g2.setFont(Tema.fuente(Font.BOLD, 18f));
        dibujarCentrado(g2, "Sin red cargada", cx, cy + 72, Tema.TEXTO);
        g2.setFont(Tema.fuente(Font.PLAIN, 12f));
        dibujarCentrado(g2, "Usa «Red → Cargar red» para abrir un archivo de datos.", cx, cy + 94, Tema.TEXTO_TENUE);
    }

    private void pintarHalosFuente(Graphics2D g2) {
        double r = radioNodo();
        for (Nodo n : red.grafo().nodos()) {
            if (n.tipo() != TipoNodo.FUENTE) continue;
            Point2D.Double p = pantalla(n.id());
            if (p == null) continue;
            boolean caido = !red.escenario().nodoOperativo(n.id());
            Color c = caido ? Tema.PELIGRO : Tema.FUENTE;
            double alcance = Math.max(95, r * 5.5 + Math.sin(pulso * Math.PI * 2) * 8);
            g2.setPaint(new RadialGradientPaint(p, (float) alcance, new float[]{0f, 0.55f, 1f},
                    new Color[]{Tema.alfa(c, caido ? 26 : 38), Tema.alfa(c, 12), Tema.alfa(c, 0)}));
            g2.fill(new Ellipse2D.Double(p.x - alcance, p.y - alcance, alcance * 2, alcance * 2));
        }
    }

    private void pintarArista(Graphics2D g2, Arista a) {
        Point2D.Double po = pantalla(a.origen()), pd = pantalla(a.destino());
        if (po == null || pd == null) return;
        double r = radioNodo() + 4;
        Point2D.Double direccion = new Point2D.Double(pd.x - po.x, pd.y - po.y);
        double largo = direccion.distance(0, 0);
        if (largo < 1) return;
        Point2D.Double u = new Point2D.Double(direccion.x / largo, direccion.y / largo);
        Point2D.Double ini = new Point2D.Double(po.x + u.x * r, po.y + u.y * r);
        Point2D.Double fin = new Point2D.Double(pd.x - u.x * r, pd.y - u.y * r);
        if (ini.distance(fin) < 2) return;

        boolean caida = !red.escenario().aristaOperativa(a.id());
        boolean seleccionada = seleccion.esArista(a.id());
        boolean hover = a.id().equals(aristaHover);
        boolean puente = analisis != null && analisis.puentes().containsKey(a.id());
        Color color = colorArista(a, caida, puente);
        if (seleccionada) color = Tema.ACENTO;
        else if (hover) color = Tema.mezclar(color, Tema.ACENTO, 0.45);

        double base = a.capacidad() <= 0 ? 5.4 : 2.2 + Math.min(4.2, Math.log1p(a.capacidad()) / 1.15);
        float ancho = (float) (base * Math.max(0.65, Math.min(1.55, escala * 1.25)));
        if (caida) ancho = Math.max(2f, ancho * 0.8f);

        g2.setStroke(new BasicStroke(ancho + 4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(3, 9, 16, 140));
        g2.draw(new java.awt.geom.Line2D.Double(ini.x, ini.y + 1.5, fin.x, fin.y + 1.5));

        if (seleccionada || hover) {
            g2.setStroke(new BasicStroke(ancho + (seleccionada ? 12f : 8f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Tema.alfa(seleccionada ? Tema.ACENTO : color, seleccionada ? 38 : 24));
            g2.draw(new java.awt.geom.Line2D.Double(ini.x, ini.y, fin.x, fin.y));
        }

        g2.setStroke(golpe(ancho, caida));
        g2.setColor(caida ? Tema.alfa(Tema.PELIGRO, 135) : Tema.alfa(oscurecer(color), 235));
        g2.draw(new java.awt.geom.Line2D.Double(ini.x, ini.y, fin.x, fin.y));

        if (!caida) {
            g2.setStroke(new BasicStroke(Math.max(1f, ancho - 2.2f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Tema.alfa(color, seleccionada ? 220 : 145));
            g2.draw(new java.awt.geom.Line2D.Double(ini.x, ini.y, fin.x, fin.y));
        }

        if (caida) {
            Point2D.Double medio = new Point2D.Double((ini.x + fin.x) / 2, (ini.y + fin.y) / 2);
            int d = 7;
            g2.setColor(new Color(10, 19, 30));
            g2.fillOval((int) (medio.x - d), (int) (medio.y - d), d * 2, d * 2);
            g2.setColor(Tema.PELIGRO);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int) medio.x - 4, (int) medio.y - 4, (int) medio.x + 4, (int) medio.y + 4);
            g2.drawLine((int) medio.x + 4, (int) medio.y - 4, (int) medio.x - 4, (int) medio.y + 4);
        }

        if (seleccionada || hover) {
            Point2D.Double m = new Point2D.Double((ini.x + fin.x) / 2, (ini.y + fin.y) / 2);
            g2.setFont(Tema.mono(9.5f));
            FontMetrics fm = g2.getFontMetrics();
            String t = a.id();
            int anchoEt = fm.stringWidth(t) + 12;
            g2.setColor(Tema.alfa(new Color(10, 20, 32), 232));
            g2.fillRoundRect((int) m.x - anchoEt / 2, (int) m.y - 22, anchoEt, 15, 7, 7);
            g2.setColor(seleccionada ? Tema.ACENTO : color);
            g2.drawString(t, (float) (m.x - fm.stringWidth(t) / 2.0), (float) m.y - 11);
        }
    }

    private Stroke golpe(float ancho, boolean discontinuo) {
        if (!discontinuo) return new BasicStroke(ancho, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        return new BasicStroke(ancho, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10,
                new float[]{Math.max(5, ancho * 2.2f), 4.5f}, 0);
    }

    private Color colorArista(Arista a, boolean caida, boolean puente) {
        if (caida) return Tema.PELIGRO;
        if (modo == ModoVista.VULNERABILIDAD) return puente ? Tema.ADVERTENCIA : Tema.alfa(Tema.BORDE, 150);
        if (modo == ModoVista.SERVICIO) {
            boolean o = red.escenario().nodoOperativo(a.origen()) && analisis != null && analisis.alcanzado(a.origen());
            boolean d = red.escenario().nodoOperativo(a.destino()) && analisis != null && analisis.alcanzado(a.destino());
            if (o && d) return Tema.alfa(Tema.EXITO, 150);
            if (o || d) return Tema.alfa(Tema.ADVERTENCIA, 130);
            return Tema.alfa(Tema.TEXTO_TENUE, 75);
        }
        if (modo == ModoVista.FALLAS) return Tema.alfa(Tema.BORDE, 120);
        return new Color(0x3D617F);
    }

    private static Color oscurecer(Color c) {
        return Tema.mezclar(c, new Color(0x08121E), 0.35);
    }

    private void pintarNodo(Graphics2D g2, Nodo n) {
        Point2D.Double p = pantalla(n.id());
        if (p == null) return;
        double r = radioNodo();
        boolean caido = !red.escenario().nodoOperativo(n.id());
        boolean hover = n.id().equals(nodoHover);
        boolean seleccionado = seleccion.esNodo(n.id());
        boolean articulacion = analisis != null && analisis.articulaciones().containsKey(n.id());
        Color tipo = Tema.colorTipo(n.tipo());
        Color estado = colorEstadoNodo(n, caido, articulacion);
        Color anillo = modo == ModoVista.GENERAL ? tipo : estado;
        if (caido) anillo = Tema.PELIGRO;
        if (seleccionado) anillo = Tema.ACENTO;
        if (hover && !seleccionado) anillo = Tema.mezclar(anillo, Color.WHITE, 0.22);

        if (seleccionado || hover) {
            double extra = seleccionado ? 6 + Math.sin(pulso * Math.PI * 2) * 2.5 : 4;
            g2.setColor(Tema.alfa(seleccionado ? Tema.ACENTO : anillo, seleccionado ? 50 : 30));
            g2.fill(new Ellipse2D.Double(p.x - r - extra, p.y - r - extra, (r + extra) * 2, (r + extra) * 2));
        }

        int sombra = (int) (r * 0.95);
        g2.setColor(new Color(0, 0, 0, 90));
        g2.fillOval((int) p.x - sombra / 2, (int) p.y + (int) (r * 0.55), sombra, (int) (sombra * 0.45));
        g2.setColor(new Color(12, 23, 37));
        g2.fill(new Ellipse2D.Double(p.x - r, p.y - r, r * 2, r * 2));
        g2.setPaint(new RadialGradientPaint(p, (float) r, new float[]{0f, 1f},
                new Color[]{Tema.mezclar(Tema.SUPERFICIE_3, anillo, 0.12), Tema.SUPERFICIE}));
        g2.fill(new Ellipse2D.Double(p.x - r + 1, p.y - r + 1, r * 2 - 2, r * 2 - 2));
        if (articulacion && modo == ModoVista.VULNERABILIDAD) {
            g2.setColor(Tema.alfa(Tema.VIOLETA, 25));
            g2.fill(new Ellipse2D.Double(p.x - r, p.y - r, r * 2, r * 2));
        }

        g2.setColor(Tema.alfa(anillo, caido ? 160 : 235));
        g2.setStroke(new BasicStroke(seleccionado ? 2.8f : 2.1f));
        g2.draw(new Ellipse2D.Double(p.x - r, p.y - r, r * 2, r * 2));

        Color icono = caido ? Tema.TEXTO_TENUE : Tema.mezclar(anillo, Color.WHITE, 0.35);
        double tamIcono = r * 0.98;
        Iconos.nodo(g2, n, red.tipo(), p.x, p.y, tamIcono, icono);

        if (caido) {
            g2.setColor(Tema.PELIGRO);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new java.awt.geom.Line2D.Double(p.x + r * 0.45, p.y - r * 0.45, p.x + r * 0.95, p.y - r * 0.95));
            g2.setColor(new Color(10, 19, 30));
            g2.fillOval((int) (p.x + r * 0.40), (int) (p.y - r * 0.55), 15, 15);
            g2.setColor(Tema.PELIGRO);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine((int) (p.x + r * 0.48), (int) (p.y - r * 0.47), (int) (p.x + r * 0.63), (int) (p.y - r * 0.62));
            g2.drawLine((int) (p.x + r * 0.63), (int) (p.y - r * 0.47), (int) (p.x + r * 0.48), (int) (p.y - r * 0.62));
        } else {
            Color punto = puntoEstado(n, articulacion);
            g2.setColor(new Color(9, 17, 27));
            g2.fillOval((int) (p.x + r * 0.58), (int) (p.y - r * 0.92), 13, 13);
            g2.setColor(punto);
            g2.fillOval((int) (p.x + r * 0.58) + 3, (int) (p.y - r * 0.92) + 3, 7, 7);
        }

        if (etiquetas && escala > 0.38) pintarEtiquetaNodo(g2, n, p, r, estado, caido);
        if (n.id().equals(nodoHover) || seleccionado) pintarValorNodo(g2, n, p, r);
    }

    private Color colorEstadoNodo(Nodo n, boolean caido, boolean articulacion) {
        if (caido) return Tema.PELIGRO;
        if (analisis == null) return Tema.colorTipo(n.tipo());
        return switch (modo) {
            case GENERAL -> Tema.colorTipo(n.tipo());
            case SERVICIO -> analisis.alcanzado(n.id()) ? Tema.EXITO : Tema.PELIGRO;
            case FALLAS -> analisis.esAfectado(n.id()) ? Tema.ADVERTENCIA : Tema.colorTipo(n.tipo());
            case FLUJO -> {
                if (n.esDispositivo()) {
                    var e = analisis.entrega(n.id());
                    if (e == null) yield Tema.PELIGRO;
                    double ratio = e.demanda() <= 0 ? 1 : e.entregado() / e.demanda();
                    yield ratio >= 0.999 ? Tema.EXITO : ratio > 0.001 ? Tema.ADVERTENCIA : Tema.PELIGRO;
                }
                yield Tema.colorTipo(n.tipo());
            }
            case VULNERABILIDAD -> articulacion ? Tema.VIOLETA : Tema.alfa(Tema.colorTipo(n.tipo()), 170);
        };
    }

    private Color puntoEstado(Nodo n, boolean articulacion) {
        if (n.esDispositivo() && analisis != null && analisis.esAfectado(n.id())) return Tema.ADVERTENCIA;
        if (analisis != null && analisis.servido(n.id())) return Tema.EXITO;
        if (analisis != null && analisis.alcanzado(n.id())) return Tema.ACENTO;
        if (n.esDispositivo()) return Tema.PELIGRO;
        if (articulacion && modo == ModoVista.VULNERABILIDAD) return Tema.VIOLETA;
        return Tema.alfa(Tema.TEXTO_TENUE, 180);
    }

    private void pintarEtiquetaNodo(Graphics2D g2, Nodo n, Point2D.Double p, double r, Color estado, boolean caido) {
        float tam = (float) Math.max(9.2, Math.min(13.5, 11.2 * escala + 0.8));
        g2.setFont(Tema.fuente(Font.BOLD, tam));
        FontMetrics fm = g2.getFontMetrics();
        String nombre = Formato.recortar(n.nombre(), fm, 155);
        int y = (int) (p.y + r + tam + 3);
        g2.setColor(Tema.alfa(Tema.FONDO, 220));
        g2.drawString(nombre, (float) (p.x - fm.stringWidth(nombre) / 2.0) + 1, y + 1);
        g2.setColor(caido ? Tema.TEXTO_TENUE : Tema.TEXTO);
        g2.drawString(nombre, (float) (p.x - fm.stringWidth(nombre) / 2.0), y);
        if (escala > 0.55) {
            g2.setFont(Tema.mono((float) Math.max(7.6, Math.min(10.5, 8.7 * escala + 1))));
            FontMetrics fm2 = g2.getFontMetrics();
            String sub = n.id() + " · " + n.tipo().name();
            String rec = Formato.recortar(sub, fm2, 150);
            g2.setColor(Tema.alfa(Tema.FONDO, 210));
            g2.drawString(rec, (float) (p.x - fm2.stringWidth(rec) / 2.0) + 1, y + fm2.getAscent() + 3);
            g2.setColor(Tema.alfa(estado == null ? Tema.TEXTO_TENUE : estado, 195));
            g2.drawString(rec, (float) (p.x - fm2.stringWidth(rec) / 2.0), y + fm2.getAscent() + 2);
        }
    }

    private void pintarValorNodo(Graphics2D g2, Nodo n, Point2D.Double p, double r) {
        if (analisis == null || !n.esDispositivo()) return;
        String texto = null;
        Color c = Tema.TEXTO_MEDIO;
        if (modo == ModoVista.SERVICIO) {
            double pr = analisis.presion(n.id());
            if (Double.isFinite(pr)) { texto = Formato.num(pr) + " " + red.tipo().unidadCarga(); c = Tema.EXITO; }
            else if (!red.escenario().nodoOperativo(n.id())) { texto = "AVERIADO"; c = Tema.PELIGRO; }
            else { texto = "SIN SERVICIO"; c = Tema.PELIGRO; }
        } else if (modo == ModoVista.FLUJO) {
            var e = analisis.entrega(n.id());
            if (e != null) {
                texto = Formato.num(e.entregado()) + "/" + Formato.num(e.demanda());
                double ratio = e.demanda() <= 0 ? 1 : e.entregado() / e.demanda();
                c = ratio >= 0.999 ? Tema.EXITO : ratio > 0.001 ? Tema.ADVERTENCIA : Tema.PELIGRO;
            } else {
                texto = "SIN SERVICIO";
                c = Tema.PELIGRO;
            }
        }
        if (texto == null) return;
        g2.setFont(Tema.mono((float) Math.max(8.2, Math.min(11, escala * 9.4 + 2))));
        FontMetrics fm = g2.getFontMetrics();
        int ancho = fm.stringWidth(texto) + 12;
        int x = (int) (p.x - ancho / 2.0);
        int y = (int) (p.y - r - 20);
        g2.setColor(Tema.alfa(new Color(7, 15, 25), 238));
        g2.fillRoundRect(x, y, ancho, 16, 8, 8);
        g2.setColor(Tema.alfa(c, 90));
        g2.drawRoundRect(x, y, ancho, 16, 8, 8);
        g2.setColor(c);
        g2.drawString(texto, x + 6, y + 11);
    }

    private void pintarLeyenda(Graphics2D g2) {
        List<ItemLeyenda> items = new ArrayList<>();
        String subtitulo;
        switch (modo) {
            case GENERAL -> {
                items.add(new ItemLeyenda("Fuente", Tema.FUENTE, false, "tank"));
                items.add(new ItemLeyenda("Distribución", Tema.DISTRIBUCION, false, "valve"));
                items.add(new ItemLeyenda("Dispositivo", Tema.DISPOSITIVO, false, "house"));
                items.add(new ItemLeyenda("Fuera de servicio", Tema.PELIGRO, true, null));
                subtitulo = "El tamaño de la tubería representa su capacidad.";
            }
            case SERVICIO -> {
                items.add(new ItemLeyenda("Con servicio", Tema.EXITO, false, null));
                items.add(new ItemLeyenda("Sin servicio", Tema.PELIGRO, false, null));
                items.add(new ItemLeyenda("Falla activa", Tema.PELIGRO, true, null));
                subtitulo = "Presión mínima requerida: " + Formato.num(red.presionMinima()) + " " + red.tipo().unidadCarga()
                        + " · pasa el cursor para ver el detalle.";
            }
            case FALLAS -> {
                items.add(new ItemLeyenda("Operativa", Tema.BORDE, true, null));
                items.add(new ItemLeyenda("Falla activa", Tema.PELIGRO, true, null));
                items.add(new ItemLeyenda("Dispositivo afectado", Tema.ADVERTENCIA, false, null));
                subtitulo = "Solo se resaltan las fallas del escenario vigente.";
            }
            case FLUJO -> {
                items.add(new ItemLeyenda("Cobertura total", Tema.EXITO, false, null));
                items.add(new ItemLeyenda("Cobertura parcial", Tema.ADVERTENCIA, false, null));
                items.add(new ItemLeyenda("Sin entrega", Tema.PELIGRO, false, null));
                subtitulo = "Flujo máximo por dispositivo · pasa el cursor para ver el detalle.";
            }
            default -> {
                items.add(new ItemLeyenda("Puente", Tema.ADVERTENCIA, true, null));
                items.add(new ItemLeyenda("Punto de articulación", Tema.VIOLETA, false, null));
                items.add(new ItemLeyenda("Falla activa", Tema.PELIGRO, true, null));
                subtitulo = "Análisis de diseño sin fallas (Tarjan + impacto real).";
            }
        }

        int ancho = 292;
        int alto = 30 + items.size() * 19;
        int x = 14;
        int y = getHeight() - alto - 44;
        g2.setColor(Tema.alfa(Tema.SUPERFICIE, 238));
        g2.fillRoundRect(x, y, ancho, alto, 13, 13);
        g2.setColor(Tema.alfa(Tema.BORDE, 175));
        g2.drawRoundRect(x, y, ancho, alto, 13, 13);
        g2.setFont(Tema.fuente(Font.BOLD, 9f));
        g2.setColor(Tema.TEXTO_TENUE);
        g2.drawString("LEYENDA  ·  " + modo.etiqueta().toUpperCase(Locale.ROOT), x + 13, y + 18);
        int iy = y + 36;
        for (ItemLeyenda it : items) {
            if (it.linea()) {
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(it.color());
                g2.drawLine(x + 14, iy - 3, x + 32, iy - 3);
                g2.fillOval(x + 21, iy - 6, 6, 6);
            } else {
                g2.setColor(Tema.alfa(it.color(), 40));
                g2.fillOval(x + 14, iy - 8, 10, 10);
                g2.setColor(it.color());
                g2.drawOval(x + 14, iy - 8, 10, 10);
            }
            g2.setFont(Tema.fuente(Font.PLAIN, 10.2f));
            g2.setColor(Tema.TEXTO_MEDIO);
            g2.drawString(it.texto(), x + 44, iy);
            iy += 19;
        }
        g2.setFont(Tema.fuente(Font.PLAIN, 9.2f));
        g2.setColor(Tema.TEXTO_TENUE);
        g2.drawString(Formato.recortar(subtitulo, g2.getFontMetrics(), ancho - 24), x + 13, y + alto + 15);
        g2.drawString("Rueda: zoom  ·  Arrastra: mover  ·  Clic: seleccionar", x + 13, y + alto + 29);
    }

    private void pintarTooltip(Graphics2D g2) {
        if (mouse == null || moviendoMapa || moviendoNodo) return;
        List<String[]> filas = new ArrayList<>();
        String titulo, subtituloDato;
        Color acento;
        if (nodoHover != null) {
            Nodo n = red.grafo().nodo(nodoHover);
            titulo = n.nombre();
            subtituloDato = n.id() + "  ·  " + n.tipo().name();
            acento = Tema.colorTipo(n.tipo());
            boolean caido = !red.escenario().nodoOperativo(n.id());
            if (n.esFuente()) {
                filas.add(new String[]{"Carga inicial", Formato.num(n.cargaInicial()) + " " + red.tipo().unidadCarga()});
                filas.add(new String[]{"Presión actual", presionTexto(n.id())});
            } else if (n.esDispositivo()) {
                filas.add(new String[]{"Demanda", Formato.num(n.consumo()) + " " + red.tipo().unidadFlujo()});
                filas.add(new String[]{"Presión", presionTexto(n.id())});
                var e = analisis == null ? null : analisis.entrega(n.id());
                filas.add(new String[]{"Entregado", e == null ? "—" : Formato.num(e.entregado()) + " " + red.tipo().unidadFlujo()});
            } else {
                filas.add(new String[]{"Presión", presionTexto(n.id())});
                filas.add(new String[]{"Capacidad", Formato.capacidad(n.capacidad(), red.tipo().unidadFlujo())});
            }
            filas.add(new String[]{"Estado", caido ? "Fuera de servicio" : "Operativo"});
            filas.add(new String[]{"Conexiones", String.valueOf(red.grafo().incidentes(n.id()).size())});
        } else if (aristaHover != null) {
            Arista a = red.grafo().arista(aristaHover);
            titulo = "Conexión " + a.id();
            subtituloDato = nombre(a.origen()) + "  ↔  " + nombre(a.destino());
            acento = Tema.ACENTO;
            filas.add(new String[]{"Longitud", Formato.num(a.longitud()) + " m"});
            filas.add(new String[]{"Capacidad", Formato.capacidad(a.capacidad(), red.tipo().unidadFlujo())});
            filas.add(new String[]{"Estado", red.escenario().aristaOperativa(a.id()) ? "Operativa" : "Fuera de servicio"});
        } else return;

        g2.setFont(Tema.fuente(Font.BOLD, 12.5f));
        FontMetrics fmT = g2.getFontMetrics();
        g2.setFont(Tema.fuente(Font.PLAIN, 10.2f));
        FontMetrics fmS = g2.getFontMetrics();
        g2.setFont(Tema.fuente(Font.PLAIN, 10.4f));
        FontMetrics fmF = g2.getFontMetrics();
        int ancho = Math.max(190, fmT.stringWidth(titulo) + 28);
        ancho = Math.max(ancho, fmS.stringWidth(subtituloDato) + 28);
        for (String[] f : filas) ancho = Math.max(ancho, fmF.stringWidth(f[0]) + fmF.stringWidth(f[1]) + 44);
        ancho = Math.min(300, ancho);
        int alto = 38 + fmS.getHeight() + filas.size() * 18 + 8;

        int x = mouse.x + 18;
        int y = mouse.y + 18;
        if (x + ancho > getWidth() - 12) x = mouse.x - ancho - 16;
        if (y + alto > getHeight() - 12) y = mouse.y - alto - 16;
        x = Math.max(12, x); y = Math.max(12, y);

        g2.setColor(new Color(4, 10, 18, 150));
        g2.fillRoundRect(x + 2, y + 3, ancho, alto, 13, 13);
        g2.setColor(Tema.alfa(new Color(16, 29, 46), 250));
        g2.fillRoundRect(x, y, ancho, alto, 13, 13);
        g2.setColor(Tema.alfa(acento, 110));
        g2.drawRoundRect(x, y, ancho, alto, 13, 13);

        g2.setFont(Tema.fuente(Font.BOLD, 12.5f));
        g2.setColor(Tema.TEXTO);
        g2.drawString(Formato.recortar(titulo, fmT, ancho - 24), x + 13, y + 21);
        g2.setFont(Tema.fuente(Font.PLAIN, 10.2f));
        g2.setColor(Tema.TEXTO_TENUE);
        g2.drawString(Formato.recortar(subtituloDato, fmS, ancho - 24), x + 13, y + 21 + fmS.getAscent() + 2);
        int sep = y + 20 + fmS.getHeight() + 5;
        g2.setColor(Tema.alfa(Tema.BORDE, 150));
        g2.drawLine(x + 12, sep, x + ancho - 12, sep);

        int fy = sep + 16;
        g2.setFont(Tema.fuente(Font.PLAIN, 10.4f));
        for (String[] f : filas) {
            g2.setColor(Tema.TEXTO_TENUE);
            g2.drawString(f[0], x + 13, fy);
            g2.setColor(Tema.TEXTO_MEDIO);
            String valor = Formato.recortar(f[1], fmF, ancho - 32 - fmF.stringWidth(f[0]));
            g2.drawString(valor, x + ancho - 13 - fmF.stringWidth(valor), fy);
            fy += 18;
        }
    }

    private String presionTexto(String id) {
        if (analisis == null) return "—";
        double p = analisis.presion(id);
        return Double.isFinite(p) ? Formato.num(p, 1) + " " + red.tipo().unidadCarga() : "Sin servicio";
    }

    private String nombre(String id) {
        return red.grafo().existeNodo(id) ? red.grafo().nodo(id).nombre() : id;
    }

    private void pintarCarga(Graphics2D g2) {
        if (!cargando) return;
        g2.setColor(Tema.alfa(Tema.FONDO, 190));
        g2.fillRect(0, 0, getWidth(), getHeight());
        int cx = getWidth() / 2, cy = getHeight() / 2;
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Tema.alfa(Tema.BORDE, 170));
        g2.drawOval(cx - 22, cy - 32, 44, 44);
        g2.setColor(Tema.ACENTO);
        g2.drawArc(cx - 22, cy - 32, 44, 44, (int) (pulso * 360), 105);
        g2.setFont(Tema.fuente(Font.BOLD, 12.5f));
        dibujarCentrado(g2, "Actualizando simulación…", cx, cy + 38, Tema.TEXTO);
        g2.setFont(Tema.fuente(Font.PLAIN, 10.5f));
        dibujarCentrado(g2, Formato.recortar(mensajeCarga, g2.getFontMetrics(), getWidth() - 80), cx, cy + 56, Tema.TEXTO_TENUE);
    }

    private void dibujarCentrado(Graphics2D g2, String texto, int cx, int y, Color color) {
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(color);
        g2.drawString(texto, cx - fm.stringWidth(texto) / 2, y);
    }

    private void zoomCentro(double factor) {
        double nueva = Math.max(0.30, Math.min(3.2, escala * factor));
        if (Math.abs(nueva - escala) < 1e-6) return;
        double cx = getWidth() / 2.0, cy = getHeight() / 2.0;
        offX = cx - (cx - offX) * (nueva / escala);
        offY = cy - (cy - offY) * (nueva / escala);
        escala = nueva;
        autoAjuste = false;
        actualizarZoom();
        repaint();
    }

    private void zoomEn(Point p, double factor) {
        double nueva = Math.max(0.30, Math.min(3.2, escala * factor));
        if (Math.abs(nueva - escala) < 1e-6) return;
        offX = p.x - (p.x - offX) * (nueva / escala);
        offY = p.y - (p.y - offY) * (nueva / escala);
        escala = nueva;
        autoAjuste = false;
        actualizarZoom();
        repaint();
    }

    private String nodoEn(Point p) {
        double r = radioNodo() + 3;
        String mejor = null;
        double mejorD = Double.MAX_VALUE;
        for (var e : posiciones.entrySet()) {
            Point2D.Double s = pantalla(e.getValue());
            double d = s.distance(p);
            if (d <= r && d < mejorD) { mejorD = d; mejor = e.getKey(); }
        }
        return mejor;
    }

    private String aristaEn(Point p) {
        if (red == null) return null;
        String mejor = null;
        double mejorD = 8;
        for (Arista a : red.grafo().aristas()) {
            Point2D.Double po = pantalla(a.origen()), pd = pantalla(a.destino());
            if (po == null || pd == null) continue;
            double d = distanciaSegmento(p, po, pd);
            if (d < mejorD) { mejorD = d; mejor = a.id(); }
        }
        return mejor;
    }

    private static double distanciaSegmento(Point p, Point2D.Double a, Point2D.Double b) {
        double dx = b.x - a.x, dy = b.y - a.y;
        double l2 = dx * dx + dy * dy;
        if (l2 == 0) return p.distance(a);
        double t = ((p.x - a.x) * dx + (p.y - a.y) * dy) / l2;
        t = Math.max(0, Math.min(1, t));
        return p.distance(a.x + t * dx, a.y + t * dy);
    }

    @Override public void doLayout() {
        Dimension pm = barraModos.getPreferredSize();
        barraModos.setBounds(14, 14, Math.min(pm.width, Math.max(200, getWidth() - 80)), pm.height);
        reorganizar.setBounds(getWidth() - 50, 14, 36, 34);
        Dimension pz = barraZoom.getPreferredSize();
        barraZoom.setBounds(getWidth() - 50, getHeight() - pz.height - 14, 38, pz.height);
    }

    private final class ManejadorRaton extends MouseAdapter {
        @Override public void mousePressed(MouseEvent e) {
            requestFocusInWindow();
            puntoPresion = e.getPoint();
            huboArrastre = false;
            ultimoX = e.getX();
            ultimoY = e.getY();
            if (SwingUtilities.isMiddleMouseButton(e)) {
                iniciarPan(e);
                return;
            }
            if (!SwingUtilities.isLeftMouseButton(e)) return;
            String nodo = nodoEn(e.getPoint());
            if (nodo != null) {
                nodoArrastrado = nodo;
                moviendoNodo = true;
                moviendoMapa = false;
                cambiarSeleccion(Seleccion.nodo(nodo));
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                return;
            }
            String arista = aristaEn(e.getPoint());
            if (arista != null) {
                cambiarSeleccion(Seleccion.arista(arista));
                moviendoNodo = false;
                return;
            }
            iniciarPan(e);
        }

        private void iniciarPan(MouseEvent e) {
            moviendoMapa = true;
            moviendoNodo = false;
            panOffX = offX;
            panOffY = offY;
            setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        }

        @Override public void mouseDragged(MouseEvent e) {
            if (puntoPresion == null) return;
            if (Math.abs(e.getX() - puntoPresion.x) > 2 || Math.abs(e.getY() - puntoPresion.y) > 2) huboArrastre = true;
            if (moviendoNodo && nodoArrastrado != null && huboArrastre) {
                Point2D.Double p = posiciones.get(nodoArrastrado);
                if (p != null) {
                    p.x += (e.getX() - ultimoX) / escala;
                    p.y += (e.getY() - ultimoY) / escala;
                    autoAjuste = false;
                    repaint();
                }
            } else if (moviendoMapa && huboArrastre) {
                offX = panOffX + (e.getX() - puntoPresion.x);
                offY = panOffY + (e.getY() - puntoPresion.y);
                autoAjuste = false;
                repaint();
            }
            ultimoX = e.getX();
            ultimoY = e.getY();
        }

        @Override public void mouseReleased(MouseEvent e) {
            if (moviendoNodo && !huboArrastre && nodoArrastrado != null) {
                cambiarSeleccion(Seleccion.nodo(nodoArrastrado));
            }
            if (moviendoMapa && !huboArrastre) {
                cambiarSeleccion(Seleccion.VACIA);
            }
            if (nodoArrastrado != null || moviendoMapa) setCursor(Cursor.getDefaultCursor());
            moviendoNodo = false;
            moviendoMapa = false;
            nodoArrastrado = null;
            puntoPresion = null;
            actualizarHover(e.getPoint());
            repaint();
        }

        @Override public void mouseMoved(MouseEvent e) {
            actualizarHover(e.getPoint());
        }

        @Override public void mouseExited(MouseEvent e) {
            mouse = null;
            nodoHover = null;
            aristaHover = null;
            setCursor(Cursor.getDefaultCursor());
            repaint();
        }

        @Override public void mouseClicked(MouseEvent e) {
            if (!SwingUtilities.isLeftMouseButton(e) || e.getClickCount() != 2) return;
            String nodo = nodoEn(e.getPoint());
            if (nodo != null) {
                if (escala < 0.95) {
                    double nueva = 1.05;
                    offX = e.getX() - (e.getX() - offX) * (nueva / escala);
                    offY = e.getY() - (e.getY() - offY) * (nueva / escala);
                    escala = nueva;
                    autoAjuste = false;
                    actualizarZoom();
                }
                centrarEnNodo(nodo);
                cambiarSeleccion(Seleccion.nodo(nodo));
            }
        }

        @Override public void mouseWheelMoved(MouseWheelEvent e) {
            double factor = Math.pow(1.13, -e.getPreciseWheelRotation());
            zoomEn(e.getPoint(), factor);
            actualizarHover(e.getPoint());
        }

        private void actualizarHover(Point p) {
            mouse = p;
            String nn = nodoEn(p);
            String aa = nn == null ? aristaEn(p) : null;
            boolean cambio = !Objects.equals(nn, nodoHover) || !Objects.equals(aa, aristaHover);
            nodoHover = nn;
            aristaHover = aa;
            if (!moviendoNodo && !moviendoMapa) {
                if (nn != null) setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                else if (aa != null) setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                else setCursor(Cursor.getDefaultCursor());
            }
            if (cambio || animaciones) repaint();
        }
    }

    /** Permite pintar el mapa completo en un BufferedImage para verificación headless. */
    public void renderizarParaPrueba(Graphics2D g2, int ancho, int alto) {
        setSize(ancho, alto);
        doLayout();
        ajustarVista();
        paint(g2);
    }
}

package redes.ui.vista;

import redes.modelo.Arista;
import redes.modelo.Nodo;
import redes.modelo.Red;
import redes.ui.*;
import redes.ui.componentes.*;
import redes.ui.layout.PilaLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Columna izquierda: métricas, cobertura, fallas activas y accesos a análisis. */
public final class PanelLateral extends JPanel {
    public interface Acciones {
        void seleccionar(Seleccion seleccion);
        void abrirAnalisis(PestanaAnalisis pestana, ModoVista modo);
    }

    private final Acciones acciones;
    private final PanelMetrica fuentes = new PanelMetrica("FUENTES", Iconos.Glifo.TANQUE, Tema.FUENTE);
    private final PanelMetrica consumidores = new PanelMetrica("CONSUMIDORES", Iconos.Glifo.CASA, Tema.DISPOSITIVO);
    private final PanelMetrica conexiones = new PanelMetrica("CONEXIONES", Iconos.Glifo.ARISTA, Tema.DISTRIBUCION);
    private final PanelMetrica afectados = new PanelMetrica("AFECTADOS", Iconos.Glifo.FALLA, Tema.PELIGRO);

    private final JLabel coberturaPct = new JLabel("—");
    private final JLabel coberturaDetalle = new JLabel("Sin red cargada");
    private final BarraProgreso barra = new BarraProgreso();
    private final JLabel servidos = new JLabel("0 con servicio");
    private final JLabel sinServicio = new JLabel("0 afectados");
    private final Pildora fallasPildora = new Pildora("0", Tema.TEXTO_TENUE);
    private final JPanel listaFallas = new JPanel();
    private final JLabel fallasExtra = new JLabel(" ");
    private final List<FilaAccion> filasAnalisis = new ArrayList<>();
    private final FilaAccion filaServicio;
    private final FilaAccion filaFallas;
    private final FilaAccion filaPlan;
    private final FilaAccion filaFlujo;
    private final FilaAccion filaVulnerabilidad;

    public PanelLateral(Acciones acciones) {
        this.acciones = acciones;
        setOpaque(false);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(280, 500));

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new PilaLayout());
        contenido.setBorder(new EmptyBorder(12, 0, 12, 2));

        JPanel grilla = new JPanel(new GridLayout(2, 2, 8, 8));
        grilla.setOpaque(false);
        grilla.add(fuentes);
        grilla.add(consumidores);
        grilla.add(conexiones);
        grilla.add(afectados);
        grilla.setMaximumSize(new Dimension(Integer.MAX_VALUE, 166));
        contenido.add(envolver(grilla));
        contenido.add(Box.createVerticalStrut(10));

        Tarjeta cobertura = new Tarjeta();
        cobertura.setLayout(new PilaLayout());
        cobertura.setAcento(Tema.ACENTO);
        cobertura.setMaximumSize(new Dimension(Integer.MAX_VALUE, 154));
        JLabel tCob = titulo("COBERTURA DEL SERVICIO");
        cobertura.add(tCob);
        cobertura.add(Box.createVerticalStrut(8));
        JPanel lineaPct = new JPanel(new BorderLayout(8, 0));
        lineaPct.setOpaque(false);
        coberturaPct.setFont(Tema.fuente(Font.BOLD, 27f));
        coberturaPct.setForeground(Tema.TEXTO);
        lineaPct.add(coberturaPct, BorderLayout.WEST);
        coberturaDetalle.setFont(Tema.fuente(Font.PLAIN, 10.5f));
        coberturaDetalle.setForeground(Tema.TEXTO_TENUE);
        coberturaDetalle.setHorizontalAlignment(SwingConstants.RIGHT);
        lineaPct.add(coberturaDetalle, BorderLayout.CENTER);
        cobertura.add(lineaPct);
        cobertura.add(Box.createVerticalStrut(7));
        barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 7));
        cobertura.add(barra);
        cobertura.add(Box.createVerticalStrut(9));
        JPanel lineaServicio = new JPanel(new BorderLayout());
        lineaServicio.setOpaque(false);
        servidos.setFont(Tema.fuente(Font.PLAIN, 10f));
        servidos.setForeground(Tema.EXITO);
        sinServicio.setFont(Tema.fuente(Font.PLAIN, 10f));
        sinServicio.setForeground(Tema.PELIGRO);
        sinServicio.setHorizontalAlignment(SwingConstants.RIGHT);
        lineaServicio.add(servidos, BorderLayout.WEST);
        lineaServicio.add(sinServicio, BorderLayout.EAST);
        cobertura.add(lineaServicio);
        contenido.add(cobertura);
        contenido.add(Box.createVerticalStrut(10));

        Tarjeta fallas = new Tarjeta();
        fallas.setLayout(new PilaLayout());
        fallas.setAcento(Tema.PELIGRO);
        JPanel cabFallas = new JPanel(new BorderLayout());
        cabFallas.setOpaque(false);
        cabFallas.add(titulo("FALLAS ACTIVAS"), BorderLayout.WEST);
        fallasPildora.setAlignmentY(Component.CENTER_ALIGNMENT);
        cabFallas.add(fallasPildora, BorderLayout.EAST);
        fallas.add(cabFallas);
        fallas.add(Box.createVerticalStrut(7));
        listaFallas.setOpaque(false);
        listaFallas.setLayout(new PilaLayout());
        fallas.add(listaFallas);
        fallasExtra.setFont(Tema.fuente(Font.PLAIN, 9.5f));
        fallasExtra.setForeground(Tema.TEXTO_TENUE);
        fallas.add(fallasExtra);
        contenido.add(fallas);
        contenido.add(Box.createVerticalStrut(10));

        Tarjeta analisisCard = new Tarjeta();
        analisisCard.setLayout(new PilaLayout());
        analisisCard.setAcento(Tema.VIOLETA);
        analisisCard.add(titulo("ANÁLISIS RÁPIDO"));
        analisisCard.add(Box.createVerticalStrut(6));
        filaServicio = new FilaAccion(Iconos.Glifo.SERVICIO, "Cobertura y presión", "0 con servicio", Tema.EXITO,
                () -> acciones.abrirAnalisis(PestanaAnalisis.SERVICIO, ModoVista.SERVICIO));
        filaFallas = new FilaAccion(Iconos.Glifo.FALLA, "Dispositivos afectados", "Sin fallas activas", Tema.PELIGRO,
                () -> acciones.abrirAnalisis(PestanaAnalisis.AFECTADOS, ModoVista.FALLAS));
        filaPlan = new FilaAccion(Iconos.Glifo.PLAN, "Plan de reparación", "Sin fallas pendientes", Tema.ADVERTENCIA,
                () -> acciones.abrirAnalisis(PestanaAnalisis.PLAN, null));
        filaFlujo = new FilaAccion(Iconos.Glifo.FLUJO, "Simulación de flujo", "Sin datos", Tema.ACENTO,
                () -> acciones.abrirAnalisis(PestanaAnalisis.CAPACIDAD, ModoVista.FLUJO));
        filaVulnerabilidad = new FilaAccion(Iconos.Glifo.ESCUDO, "Vulnerabilidad", "Puentes y articulaciones", Tema.VIOLETA,
                () -> acciones.abrirAnalisis(PestanaAnalisis.VULNERABILIDAD, ModoVista.VULNERABILIDAD));
        filasAnalisis.add(filaServicio);
        filasAnalisis.add(filaFallas);
        filasAnalisis.add(filaPlan);
        filasAnalisis.add(filaFlujo);
        filasAnalisis.add(filaVulnerabilidad);
        for (FilaAccion f : filasAnalisis) analisisCard.add(f);
        contenido.add(analisisCard);
        contenido.add(Box.createVerticalGlue());

        add(Tema.scroll(contenido), BorderLayout.CENTER);
        actualizar(null, null, ModoVista.GENERAL);
    }

    private JComponent envolver(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height > 0 ? c.getPreferredSize().height : 166));
        return p;
    }

    private JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fuente(Font.BOLD, 8.8f));
        l.setForeground(Tema.TEXTO_TENUE);
        return l;
    }

    public void actualizar(Red red, AnalisisRed analisis, ModoVista modo) {
        if (red == null) {
            fuentes.setValor("—");
            consumidores.setValor("—");
            conexiones.setValor("—");
            afectados.setValor("—");
            afectados.setAlerta(false);
            coberturaPct.setText("—");
            coberturaPct.setForeground(Tema.TEXTO_TENUE);
            coberturaDetalle.setText("Sin red cargada");
            barra.setValor(0);
            servidos.setText("0 con servicio");
            sinServicio.setText("0 afectados");
            fallasPildora.setText("0");
            fallasPildora.setColor(Tema.TEXTO_TENUE);
            listaFallas.removeAll();
            JLabel vacio = mensajeVacio("Carga una red para comenzar.");
            listaFallas.add(vacio);
            fallasExtra.setText(" ");
            filaServicio.setDetalle("Sin red");
            filaFallas.setDetalle("Sin red");
            filaPlan.setDetalle("Sin red");
            filaFlujo.setDetalle("Sin red");
            filaVulnerabilidad.setDetalle("Sin red");
            revalidate();
            repaint();
            return;
        }

        fuentes.setValor(String.valueOf(red.fuentes().size()));
        consumidores.setValor(String.valueOf(red.dispositivos().size()));
        conexiones.setValor(String.valueOf(red.grafo().aristas().size()));
        int nAfectados = analisis == null ? 0 : analisis.afectados().size();
        afectados.setValor(String.valueOf(nAfectados));
        afectados.setAlerta(nAfectados > 0);

        int total = red.dispositivos().size();
        int servidosN = analisis == null ? 0 : analisis.servidos().size();
        double cob = total == 0 ? 0 : (double) servidosN / total;
        coberturaPct.setText(Formato.porcentaje(cob));
        coberturaPct.setForeground(cob >= 0.75 ? Tema.EXITO : cob >= 0.4 ? Tema.ADVERTENCIA : Tema.PELIGRO);
        coberturaDetalle.setText(servidosN + " de " + total + " dispositivos");
        barra.setValor(cob);
        barra.setColor(cob >= 0.75 ? Tema.EXITO : cob >= 0.4 ? Tema.ADVERTENCIA : Tema.PELIGRO);
        servidos.setText(servidosN + " con servicio");
        sinServicio.setText(nAfectados + " afectados");

        int fallas = red.escenario().totalFallas();
        fallasPildora.setText(String.valueOf(fallas));
        fallasPildora.setColor(fallas > 0 ? Tema.PELIGRO : Tema.EXITO);
        listaFallas.removeAll();
        if (fallas == 0) {
            listaFallas.add(mensajeVacio("Sin fallas registradas."));
        } else {
            List<Seleccion> activas = new ArrayList<>();
            for (String id : red.escenario().nodosCaidos()) activas.add(Seleccion.nodo(id));
            for (String id : red.escenario().aristasCaidas()) activas.add(Seleccion.arista(id));
            int max = Math.min(5, activas.size());
            for (int i = 0; i < max; i++) {
                Seleccion s = activas.get(i);
                listaFallas.add(new FilaFalla(red, s));
            }
            fallasExtra.setText(activas.size() > max ? "+" + (activas.size() - max) + " fallas más · usa Reparar" : " ");
        }

        if (analisis != null) {
            filaServicio.setDetalle(servidosN + " de " + total + " · " + Formato.porcentaje(cob));
            filaFallas.setDetalle(nAfectados + " afectados · " + fallas + " fallas");
            if (analisis.plan().isEmpty()) {
                filaPlan.setDetalle(fallas == 0 ? "Sin fallas pendientes" : "Plan sin pasos");
            } else {
                var primero = analisis.plan().get(0);
                filaPlan.setDetalle(analisis.plan().size() + " pasos · primero " + primero.id());
            }
            filaFlujo.setDetalle(Formato.num(analisis.entregadoTotal()) + " de "
                    + Formato.num(analisis.demandaConectada()) + " " + red.tipo().unidadFlujo() + " entregados");
            long criticos = analisis.vulnerabilidades().stream().filter(h -> !h.aislados().isEmpty()).count();
            filaVulnerabilidad.setDetalle(criticos + " hallazgos con impacto real");
        }
        for (FilaAccion f : filasAnalisis) f.setActivo(false);
        switch (modo) {
            case SERVICIO -> filaServicio.setActivo(true);
            case FALLAS -> filaFallas.setActivo(true);
            case FLUJO -> filaFlujo.setActivo(true);
            case VULNERABILIDAD -> filaVulnerabilidad.setActivo(true);
            default -> { }
        }
        revalidate();
        repaint();
    }

    private JLabel mensajeVacio(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Tema.fuente(Font.PLAIN, 10.2f));
        l.setForeground(Tema.TEXTO_TENUE);
        l.setBorder(new EmptyBorder(2, 2, 3, 0));
        return l;
    }

    private final class FilaFalla extends JComponent {
        private final Seleccion seleccion;
        private final String id;
        private final String detalle;
        private final boolean esArista;
        private boolean hover;

        FilaFalla(Red red, Seleccion s) {
            this.seleccion = s;
            this.esArista = s.tipo() == Seleccion.Tipo.ARISTA;
            this.id = s.id();
            if (esArista) {
                Arista a = red.grafo().arista(id);
                detalle = red.grafo().nodo(a.origen()).nombre() + " ↔ " + red.grafo().nodo(a.destino()).nombre();
            } else {
                Nodo n = red.grafo().nodo(id);
                detalle = Formato.titulo(n.tipo().name()) + " · " + n.nombre();
            }
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(200, 30));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            setToolTipText("Seleccionar en el mapa");
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { acciones.seleccionar(seleccion); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (hover) {
                g2.setColor(Tema.alfa(Tema.SUPERFICIE_3, 170));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
            g2.setColor(Tema.alfa(Tema.PELIGRO, 35));
            g2.fillOval(3, getHeight() / 2 - 7, 14, 14);
            Iconos.dibujar(g2, esArista ? Iconos.Glifo.ARISTA : Iconos.Glifo.NODO,
                    6, getHeight() / 2.0 - 4, 8, Tema.PELIGRO);
            g2.setFont(Tema.mono(9.5f));
            g2.setColor(Tema.PELIGRO);
            g2.drawString(id, 23, getHeight() / 2 + 3);
            g2.setFont(Tema.fuente(Font.PLAIN, 9.2f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Tema.TEXTO_TENUE);
            String disp = Formato.recortar(detalle, fm, getWidth() - 68);
            g2.drawString(disp, 60, getHeight() / 2 + 3);
            g2.dispose();
        }
    }

    private static final class PanelMetrica extends JComponent {
        private final String titulo;
        private final Iconos.Glifo glifo;
        private final Color acento;
        private String valor = "—";
        private boolean alerta;

        PanelMetrica(String titulo, Iconos.Glifo glifo, Color acento) {
            this.titulo = titulo;
            this.glifo = glifo;
            this.acento = acento;
            setOpaque(false);
            setPreferredSize(new Dimension(110, 78));
        }

        void setValor(String valor) { this.valor = valor; repaint(); }
        void setAlerta(boolean alerta) { this.alerta = alerta; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Tema.SUPERFICIE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            Color c = alerta ? Tema.PELIGRO : acento;
            g2.setColor(Tema.BORDE_SUAVE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(Tema.alfa(c, 22));
            g2.fillRoundRect(9, 9, 24, 24, 7, 7);
            Iconos.dibujar(g2, glifo, 15, 15, 12, c);
            g2.setFont(Tema.fuente(Font.BOLD, 7.9f));
            g2.setColor(Tema.TEXTO_TENUE);
            g2.drawString(titulo, 10, 51);
            g2.setFont(Tema.fuente(Font.BOLD, 20f));
            g2.setColor(alerta ? Tema.PELIGRO : Tema.TEXTO);
            g2.drawString(valor, 10, 69);
            g2.dispose();
        }
    }
}

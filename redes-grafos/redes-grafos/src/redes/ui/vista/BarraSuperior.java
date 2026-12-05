package redes.ui.vista;

import redes.modelo.Red;
import redes.modelo.TipoRed;
import redes.ui.*;
import redes.ui.componentes.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;

/** Cabecera de la aplicación: marca, red activa, estado y acciones principales. */
public final class BarraSuperior extends JPanel {
    public interface Acciones {
        void cargarRed();
        void nuevaFalla();
        void reparar();
        void abrirAnalisis();
        void abrirPlan();
        void ayuda();
        void ajustes();
        void agregarNodo();
        void agregarArista();
        void limpiarFallas();
    }

    private final Acciones acciones;
    private final PanelMarca marca = new PanelMarca();
    private final ChipRed chip = new ChipRed();
    private final Pildora estado = new Pildora("SIN RED", Tema.TEXTO_TENUE);
    private final Boton menuRed;
    private final Boton nuevaFalla;
    private final Boton reparar;
    private final Boton analisis;
    private final Boton plan;

    public BarraSuperior(Acciones acciones) {
        this.acciones = acciones;
        setOpaque(true);
        setBackground(Tema.FONDO);
        setLayout(new BorderLayout(12, 0));
        setBorder(new EmptyBorder(11, 16, 10, 16));
        setPreferredSize(new Dimension(800, 68));

        JPanel izquierda = new JPanel();
        izquierda.setOpaque(false);
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.X_AXIS));
        marca.setPreferredSize(new Dimension(164, 42));
        marca.setMaximumSize(new Dimension(164, 42));
        izquierda.add(marca);
        izquierda.add(Box.createHorizontalStrut(14));
        izquierda.add(new SeparadorVertical());
        izquierda.add(Box.createHorizontalStrut(14));
        chip.setPreferredSize(new Dimension(238, 42));
        chip.setMaximumSize(new Dimension(238, 42));
        izquierda.add(chip);
        izquierda.add(Box.createHorizontalStrut(14));
        estado.setAlignmentY(Component.CENTER_ALIGNMENT);
        izquierda.add(estado);
        add(izquierda, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        derecha.setOpaque(false);
        menuRed = new Boton("Red", Iconos.Glifo.CHEVRON, Boton.Variante.FANTASMA);
        menuRed.setToolTipText("Cargar red, agregar componentes o limpiar fallas");
        menuRed.addActionListener(e -> abrirMenuRed());
        nuevaFalla = new Boton("Nueva falla", Iconos.Glifo.FALLA, Boton.Variante.PELIGRO);
        nuevaFalla.addActionListener(e -> acciones.nuevaFalla());
        reparar = new Boton("Reparar", Iconos.Glifo.REPARAR, Boton.Variante.EXITO);
        reparar.addActionListener(e -> acciones.reparar());
        analisis = new Boton("Análisis", Iconos.Glifo.ANALISIS, Boton.Variante.PRIMARIO);
        analisis.addActionListener(e -> acciones.abrirAnalisis());
        plan = new Boton(Iconos.Glifo.PLAN, Boton.Variante.FANTASMA);
        plan.setToolTipText("Plan de reparación priorizado (Ctrl+P)");
        plan.addActionListener(e -> acciones.abrirPlan());
        Boton ayuda = new Boton(Iconos.Glifo.AYUDA, Boton.Variante.FANTASMA);
        ayuda.setToolTipText("Centro de ayuda");
        ayuda.addActionListener(e -> acciones.ayuda());
        Boton ajustes = new Boton(Iconos.Glifo.AJUSTES, Boton.Variante.FANTASMA);
        ajustes.setToolTipText("Ajustes y parámetros de la red");
        ajustes.addActionListener(e -> acciones.ajustes());
        derecha.add(menuRed);
        derecha.add(nuevaFalla);
        derecha.add(reparar);
        derecha.add(analisis);
        derecha.add(plan);
        derecha.add(ayuda);
        derecha.add(ajustes);
        add(derecha, BorderLayout.EAST);

        actualizar(null, null, null);
    }

    public void actualizar(Red red, AnalisisRed resultadoAnalisis, Path ruta) {
        if (red == null) {
            chip.setDatos("Sin red cargada", "Carga un archivo para comenzar", TipoRed.AGUA);
            estado.setText("SIN RED");
            estado.setColor(Tema.TEXTO_TENUE);
            estado.conPunto(true);
            nuevaFalla.setEnabled(false);
            reparar.setEnabled(false);
            reparar.setToolTipText("No hay fallas para reparar");
            analisis.setEnabled(false);
            plan.setEnabled(false);
            plan.setToolTipText("Carga una red para consultar el plan");
            menuRed.setEnabled(true);
            marca.setAcento(Tema.ACENTO);
        } else {
            String meta = red.tipo() + "  ·  " + red.grafo().nodos().size() + " nodos  ·  "
                    + red.grafo().aristas().size() + " conexiones";
            chip.setDatos(red.nombre(), meta, red.tipo());
            int fallas = red.escenario().totalFallas();
            int afectados = resultadoAnalisis == null ? 0 : resultadoAnalisis.afectados().size();
            if (afectados > 0) {
                estado.setText("SERVICIO CRÍTICO");
                estado.setColor(Tema.PELIGRO);
            } else if (fallas > 0) {
                estado.setText("DEGRADADA");
                estado.setColor(Tema.ADVERTENCIA);
            } else {
                estado.setText("OPERATIVA");
                estado.setColor(Tema.EXITO);
            }
            estado.conPunto(true);
            nuevaFalla.setEnabled(true);
            reparar.setEnabled(fallas > 0);
            reparar.setToolTipText(fallas > 0 ? "Reparar un componente (" + fallas + " fallas activas)" : "No hay fallas registradas");
            analisis.setEnabled(true);
            plan.setEnabled(true);
            plan.setToolTipText(fallas > 0
                    ? "Plan de reparación priorizado (" + fallas + " fallas) · Ctrl+P"
                    : "Plan de reparación · sin fallas pendientes · Ctrl+P");
            marca.setAcento(Iconos.acentoRed(red.tipo()));
        }
        revalidate();
        repaint();
    }

    private void abrirMenuRed() {
        MenuOscuro menu = new MenuOscuro();
        menu.agregar("Cargar red…", Iconos.Glifo.CARGA, acciones::cargarRed);
        menu.separador();
        menu.agregar("Agregar nodo…", Iconos.Glifo.NODO, acciones::agregarNodo);
        menu.agregar("Agregar conexión…", Iconos.Glifo.ARISTA, acciones::agregarArista);
        menu.separador();
        menu.agregar("Limpiar todas las fallas", Iconos.Glifo.LIMPIAR, acciones::limpiarFallas);
        menu.show(menuRed, 0, menuRed.getHeight() + 5);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Tema.BORDE_SUAVE);
        g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
    }

    private static final class SeparadorVertical extends JComponent {
        SeparadorVertical() { setPreferredSize(new Dimension(1, 28)); setMaximumSize(new Dimension(1, 28)); }
        @Override protected void paintComponent(Graphics g) {
            g.setColor(Tema.BORDE);
            g.drawLine(0, 0, 0, getHeight());
        }
    }

    private static final class PanelMarca extends JComponent {
        private Color acento = Tema.ACENTO;
        PanelMarca() { setOpaque(false); }
        void setAcento(Color acento) { this.acento = acento; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int tam = 36, y = (getHeight() - tam) / 2;
            g2.setColor(Tema.alfa(acento, 24));
            g2.fillRoundRect(0, y, tam, tam, 11, 11);
            g2.setColor(Tema.alfa(acento, 80));
            g2.drawRoundRect(0, y, tam - 1, tam - 1, 11, 11);
            Iconos.dibujar(g2, Iconos.Glifo.RED, 7, y + 7, 22, acento);
            g2.setFont(Tema.fuente(Font.BOLD, 17f));
            g2.setColor(Tema.TEXTO);
            g2.drawString("NEXO", 46, y + 17);
            g2.setFont(Tema.fuente(Font.PLAIN, 8.5f));
            g2.setColor(Tema.TEXTO_TENUE);
            g2.drawString("MONITOR DE REDES", 46, y + 29);
            g2.dispose();
        }
    }

    private static final class ChipRed extends JComponent {
        private String nombre = "";
        private String meta = "";
        private TipoRed tipo = TipoRed.AGUA;
        ChipRed() { setOpaque(false); }
        void setDatos(String nombre, String meta, TipoRed tipo) {
            this.nombre = nombre; this.meta = meta; this.tipo = tipo; repaint();
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Tema.SUPERFICIE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 11, 11);
            g2.setColor(Tema.BORDE_SUAVE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 11, 11);
            Color acento = Iconos.acentoRed(tipo);
            g2.setColor(Tema.alfa(acento, 20));
            g2.fillRoundRect(8, 8, 26, 26, 8, 8);
            Iconos.dibujar(g2, tipo == TipoRed.ELECTRICA ? Iconos.Glifo.RAYO : Iconos.Glifo.GOTA,
                    15, 15, 13, acento);
            g2.setFont(Tema.fuente(Font.BOLD, 11.5f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Tema.TEXTO);
            g2.drawString(Formato.recortar(nombre, fm, getWidth() - 46), 42, 19);
            g2.setFont(Tema.fuente(Font.PLAIN, 8.8f));
            g2.setColor(Tema.TEXTO_TENUE);
            g2.drawString(Formato.recortar(meta, g2.getFontMetrics(), getWidth() - 46), 42, 31);
            g2.dispose();
        }
    }
}

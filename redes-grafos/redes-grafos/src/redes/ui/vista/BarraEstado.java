package redes.ui.vista;

import redes.modelo.Red;
import redes.ui.*;
import redes.ui.ControladorRed;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Barra inferior: mensajes, resumen del análisis y datos de la red. */
public final class BarraEstado extends JPanel {
    private final JLabel punto = new JLabel("●");
    private final JLabel mensaje = new JLabel("Listo.");
    private final JLabel resumen = new JLabel("Sin red cargada");
    private final JLabel datos = new JLabel("—");
    private String ultimoMensaje = "Listo.";
    private Color ultimoColor = Tema.TEXTO_TENUE;
    private boolean ocupado;

    public BarraEstado() {
        setOpaque(true);
        setBackground(Tema.FONDO_2);
        setLayout(new BorderLayout(10, 0));
        setBorder(new EmptyBorder(0, 16, 0, 16));
        setPreferredSize(new Dimension(800, 31));

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        izquierda.setOpaque(false);
        punto.setFont(Tema.fuente(Font.BOLD, 10f));
        punto.setForeground(Tema.TEXTO_TENUE);
        mensaje.setFont(Tema.fuente(Font.PLAIN, 10.5f));
        mensaje.setForeground(Tema.TEXTO_MEDIO);
        izquierda.add(punto);
        izquierda.add(mensaje);
        add(izquierda, BorderLayout.WEST);

        resumen.setFont(Tema.fuente(Font.PLAIN, 10f));
        resumen.setForeground(Tema.TEXTO_TENUE);
        resumen.setHorizontalAlignment(SwingConstants.CENTER);
        add(resumen, BorderLayout.CENTER);

        datos.setFont(Tema.mono(9.5f));
        datos.setForeground(Tema.TEXTO_TENUE);
        datos.setHorizontalAlignment(SwingConstants.RIGHT);
        add(datos, BorderLayout.EAST);
    }

    public void notificar(String texto, ControladorRed.Nivel nivel) {
        ultimoMensaje = texto;
        ultimoColor = switch (nivel) {
            case INFO -> Tema.TEXTO_MEDIO;
            case EXITO -> Tema.EXITO;
            case ADVERTENCIA -> Tema.ADVERTENCIA;
            case ERROR -> Tema.PELIGRO;
        };
        if (!ocupado) aplicar(ultimoMensaje, ultimoColor);
        revalidate();
        repaint();
    }

    public void ocupado(boolean ocupado, String texto) {
        this.ocupado = ocupado;
        if (ocupado) {
            aplicar(texto == null || texto.isBlank() ? "Procesando…" : texto, Tema.ACENTO);
        } else {
            aplicar(ultimoMensaje, ultimoColor);
        }
        revalidate();
        repaint();
    }

    public void actualizar(Red red, AnalisisRed analisis, ModoVista modo, double zoom) {
        if (red == null || analisis == null) {
            resumen.setText("Sin red cargada");
            datos.setText("—");
            return;
        }
        int fallas = red.escenario().totalFallas();
        int afectados = analisis.afectados().size();
        resumen.setText("Cobertura " + Formato.porcentaje(analisis.cobertura())
                + "  ·  " + afectados + " afectados  ·  " + fallas + " fallas"
                + "  ·  " + modo.etiqueta());
        datos.setText(red.grafo().nodos().size() + " nodos  ·  " + red.grafo().aristas().size()
                + " conexiones  ·  " + Math.round(zoom * 100) + "%");
        revalidate();
        repaint();
    }

    private void aplicar(String texto, Color color) {
        mensaje.setText(texto);
        mensaje.setForeground(color);
        punto.setForeground(color);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Tema.BORDE_SUAVE);
        g.drawLine(0, 0, getWidth(), 0);
    }
}

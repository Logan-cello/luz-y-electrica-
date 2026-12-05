package redes.ui.componentes;

import redes.modelo.Nodo;
import redes.modelo.TipoRed;
import redes.ui.Tema;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.*;

/** Iconografía vectorial propia, dibujada con Graphics2D (sin dependencias externas). */
public final class Iconos {
    private Iconos() { }

    public enum Glifo {
        RED, CARGA, FALLA, REPARAR, ANALISIS, AYUDA, AJUSTES, NODO, ARISTA,
        TANQUE, VALVULA, RAYO, CASA, ENCHUFE, GOTA, ZOOM_MAS, ZOOM_MENOS,
        AJUSTAR, REORGANIZAR, CERRAR, CHEVRON, INFO, EXITO, PLAN, ESCUDO,
        FLUJO, SERVICIO, VULNERABILIDAD, DOCUMENTO, CARPETA, LIMPIAR, CONSOLA, UBICACION,
        MAS, MENOS, BUSCAR, PANEL
    }

    public static Icon icono(Glifo glifo, Color color, int tam) {
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                dibujar(g2, glifo, x, y, tam, color);
                g2.dispose();
            }
            @Override public int getIconWidth() { return tam; }
            @Override public int getIconHeight() { return tam; }
        };
    }

    public static void nodo(Graphics2D g, Nodo n, TipoRed tipoRed, double cx, double cy, double tam, Color color) {
        Glifo glifo = switch (n.tipo()) {
            case FUENTE -> tipoRed == TipoRed.AGUA ? Glifo.TANQUE : Glifo.RAYO;
            case DISTRIBUCION -> Glifo.VALVULA;
            case SUBESTACION -> Glifo.RAYO;
            case DISPOSITIVO -> tipoRed == TipoRed.AGUA ? Glifo.CASA : Glifo.ENCHUFE;
        };
        dibujar(g, glifo, cx - tam / 2, cy - tam / 2, tam, color);
    }

    public static void dibujar(Graphics2D g, Glifo glifo, double x, double y, double tam, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.scale(tam / 24.0, tam / 24.0);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (glifo) {
            case RED -> {
                g2.draw(new Line2D.Double(5.5, 17.5, 12, 6.5));
                g2.draw(new Line2D.Double(12, 6.5, 18.5, 17.5));
                g2.draw(new Line2D.Double(5.5, 17.5, 18.5, 17.5));
                g2.fill(new Ellipse2D.Double(3.5, 15.5, 4, 4));
                g2.fill(new Ellipse2D.Double(10, 4.5, 4, 4));
                g2.fill(new Ellipse2D.Double(16.5, 15.5, 4, 4));
            }
            case TANQUE -> {
                g2.draw(new RoundRectangle2D.Double(4, 7, 16, 12, 3, 3));
                g2.draw(new Line2D.Double(4, 11.5, 20, 11.5));
                Path2D ola = new Path2D.Double();
                ola.moveTo(6.5, 15.2);
                ola.curveTo(9, 13.6, 10.5, 16.8, 13, 15.2);
                ola.curveTo(15.5, 13.6, 17, 16.8, 18.5, 15.2);
                g2.draw(ola);
            }
            case VALVULA -> {
                g2.draw(new Ellipse2D.Double(9, 9, 6, 6));
                g2.draw(new Line2D.Double(12, 9, 12, 3.5));
                g2.draw(new Line2D.Double(3.5, 12, 9, 12));
                g2.draw(new Line2D.Double(15, 12, 20.5, 12));
                g2.draw(new Line2D.Double(12, 15, 12, 20.5));
                g2.fill(new Ellipse2D.Double(10.5, 10.5, 3, 3));
            }
            case RAYO -> {
                Path2D p = new Path2D.Double();
                p.moveTo(13.5, 2.5); p.lineTo(5.5, 13.5); p.lineTo(11.2, 13.5);
                p.lineTo(10, 21.5); p.lineTo(18.5, 10.2); p.lineTo(12.8, 10.2); p.closePath();
                g2.draw(p);
            }
            case CASA -> {
                g2.draw(new Path2D.Double() {{ moveTo(3.5, 11.5); lineTo(12, 4.5); lineTo(20.5, 11.5); }});
                g2.draw(new Path2D.Double() {{ moveTo(5.5, 10.5); lineTo(5.5, 20.5); lineTo(18.5, 20.5); lineTo(18.5, 10.5); }});
                g2.draw(new RoundRectangle2D.Double(10, 14, 4, 6.5, 1, 1));
            }
            case ENCHUFE -> {
                g2.draw(new RoundRectangle2D.Double(5.5, 8, 13, 8, 3, 3));
                g2.draw(new Line2D.Double(9, 8, 8.5, 3.5));
                g2.draw(new Line2D.Double(15, 8, 15.5, 3.5));
                g2.draw(new Line2D.Double(10, 16, 9.5, 21));
                g2.draw(new Line2D.Double(14, 16, 14.5, 21));
            }
            case GOTA -> {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 2.8);
                p.curveTo(12, 2.8, 5.5, 11.2, 5.5, 15.2);
                p.curveTo(5.5, 19, 8.4, 21.2, 12, 21.2);
                p.curveTo(15.6, 21.2, 18.5, 19, 18.5, 15.2);
                p.curveTo(18.5, 11.2, 12, 2.8, 12, 2.8);
                p.closePath();
                g2.draw(p);
            }
            case CARGA -> {
                g2.draw(new Line2D.Double(12, 3, 12, 15));
                g2.draw(new Path2D.Double() {{ moveTo(7.5, 10.5); lineTo(12, 15.5); lineTo(16.5, 10.5); }});
                g2.draw(new Path2D.Double() {{ moveTo(4, 15); lineTo(4, 20); lineTo(20, 20); lineTo(20, 15); }});
            }
            case FALLA -> {
                g2.draw(new Path2D.Double() {{ moveTo(12, 3); lineTo(22, 21); lineTo(2, 21); closePath(); }});
                g2.draw(new Line2D.Double(12, 9, 12, 15));
                g2.fill(new Ellipse2D.Double(11.1, 17.2, 1.8, 1.8));
            }
            case REPARAR -> {
                Path2D p = new Path2D.Double();
                p.moveTo(4.2, 19.8);
                p.lineTo(13.4, 10.6);
                p.curveTo(11.8, 8.2, 12.4, 5.2, 14.6, 3.3);
                p.lineTo(17.4, 6.1);
                p.lineTo(19.6, 4.1);
                p.curveTo(21.2, 6.7, 20.5, 10, 18.2, 11.4);
                p.curveTo(16.5, 12.4, 14.5, 12.2, 13.1, 11.5);
                p.lineTo(4.8, 20.4);
                p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Double(14.6, 3.3, 16, 8.4));
            }
            case ANALISIS -> {
                g2.draw(new Line2D.Double(3.5, 20.5, 20.5, 20.5));
                g2.draw(new RoundRectangle2D.Double(5, 13, 3, 6, 1, 1));
                g2.draw(new RoundRectangle2D.Double(10.5, 9, 3, 10, 1, 1));
                g2.draw(new RoundRectangle2D.Double(16, 4.5, 3, 14.5, 1, 1));
                g2.draw(new Line2D.Double(5, 10, 11, 6));
                g2.draw(new Line2D.Double(11, 6, 17, 3.8));
            }
            case AYUDA -> {
                g2.draw(new Ellipse2D.Double(2.8, 2.8, 18.4, 18.4));
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                String q = "?";
                g2.drawString(q, (float) (12 - fm.stringWidth(q) / 2.0), 16.4f);
            }
            case AJUSTES -> {
                g2.draw(new Line2D.Double(4, 7, 20, 7));
                g2.draw(new Line2D.Double(4, 12, 20, 12));
                g2.draw(new Line2D.Double(4, 17, 20, 17));
                g2.fill(new Ellipse2D.Double(8.5, 5.2, 3.6, 3.6));
                g2.fill(new Ellipse2D.Double(14, 10.2, 3.6, 3.6));
                g2.fill(new Ellipse2D.Double(7, 15.2, 3.6, 3.6));
            }
            case NODO -> {
                g2.draw(new Ellipse2D.Double(4, 4, 16, 16));
                g2.fill(new Ellipse2D.Double(9.5, 9.5, 5, 5));
            }
            case ARISTA -> {
                g2.draw(new Line2D.Double(6, 18, 18, 6));
                g2.draw(new Ellipse2D.Double(2.8, 15.2, 5.6, 5.6));
                g2.draw(new Ellipse2D.Double(15.6, 3.2, 5.6, 5.6));
            }
            case ZOOM_MAS, ZOOM_MENOS -> {
                g2.draw(new Ellipse2D.Double(3, 3, 12.5, 12.5));
                g2.draw(new Line2D.Double(14.6, 14.6, 21, 21));
                g2.draw(new Line2D.Double(6.5, 9.2, 12, 9.2));
                if (glifo == Glifo.ZOOM_MAS) g2.draw(new Line2D.Double(9.2, 6.5, 9.2, 12));
            }
            case AJUSTAR -> {
                g2.draw(new Path2D.Double() {{ moveTo(4, 9); lineTo(4, 4); lineTo(9, 4); }});
                g2.draw(new Path2D.Double() {{ moveTo(15, 4); lineTo(20, 4); lineTo(20, 9); }});
                g2.draw(new Path2D.Double() {{ moveTo(20, 15); lineTo(20, 20); lineTo(15, 20); }});
                g2.draw(new Path2D.Double() {{ moveTo(9, 20); lineTo(4, 20); lineTo(4, 15); }});
            }
            case REORGANIZAR -> {
                g2.draw(new Line2D.Double(6, 7, 6, 17));
                g2.draw(new Line2D.Double(6, 7, 16, 12));
                g2.draw(new Line2D.Double(6, 17, 16, 12));
                g2.fill(new Ellipse2D.Double(4.2, 5.2, 3.6, 3.6));
                g2.fill(new Ellipse2D.Double(4.2, 15.2, 3.6, 3.6));
                g2.fill(new Ellipse2D.Double(16.2, 10.2, 3.6, 3.6));
                g2.draw(new Arc2D.Double(14, 16.5, 6, 4.5, 20, 230, Arc2D.OPEN));
                g2.draw(new Path2D.Double() {{ moveTo(20.5, 16.8); lineTo(20.4, 19.5); lineTo(17.8, 19.2); }});
            }
            case CERRAR -> {
                g2.draw(new Line2D.Double(6, 6, 18, 18));
                g2.draw(new Line2D.Double(18, 6, 6, 18));
            }
            case CHEVRON -> g2.draw(new Path2D.Double() {{ moveTo(6, 9.5); lineTo(12, 15); lineTo(18, 9.5); }});
            case INFO -> {
                g2.draw(new Ellipse2D.Double(2.8, 2.8, 18.4, 18.4));
                g2.fill(new Ellipse2D.Double(11.1, 6.2, 1.8, 1.8));
                g2.draw(new Line2D.Double(12, 10, 12, 17.5));
            }
            case EXITO -> {
                g2.draw(new Ellipse2D.Double(2.8, 2.8, 18.4, 18.4));
                g2.draw(new Path2D.Double() {{ moveTo(7, 12.4); lineTo(10.6, 16); lineTo(17.3, 8.4); }});
            }
            case PLAN -> {
                g2.draw(new RoundRectangle2D.Double(5, 4.5, 14, 17, 2, 2));
                g2.draw(new RoundRectangle2D.Double(9, 2.6, 6, 3.6, 1.5, 1.5));
                g2.draw(new Line2D.Double(8, 10, 10.5, 12.4));
                g2.draw(new Line2D.Double(10.5, 12.4, 15.5, 7.8));
                g2.draw(new Line2D.Double(8, 16.5, 16, 16.5));
                g2.draw(new Line2D.Double(8, 19, 13, 19));
            }
            case ESCUDO -> {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 2.5);
                p.lineTo(20, 6);
                p.lineTo(20, 12.2);
                p.curveTo(20, 17.2, 16.2, 20.2, 12, 22);
                p.curveTo(7.8, 20.2, 4, 17.2, 4, 12.2);
                p.lineTo(4, 6);
                p.closePath();
                g2.draw(p);
                g2.draw(new Path2D.Double() {{ moveTo(8.2, 12.1); lineTo(11, 15); lineTo(16, 9.4); }});
            }
            case FLUJO -> {
                for (int i = 0; i < 3; i++) {
                    Path2D p = new Path2D.Double();
                    double fila = 7 + i * 5;
                    p.moveTo(3, fila);
                    p.curveTo(7, fila - 3, 9, fila + 3, 13, fila);
                    p.curveTo(17, fila - 3, 19, fila + 3, 21, fila);
                    g2.draw(p);
                }
            }
            case SERVICIO -> {
                g2.draw(new Arc2D.Double(4, 9, 16, 16, 35, 110, Arc2D.OPEN));
                g2.draw(new Arc2D.Double(8, 13, 8, 8, 35, 110, Arc2D.OPEN));
                g2.fill(new Ellipse2D.Double(11, 17, 2, 2));
                g2.draw(new Line2D.Double(12, 18, 12, 21));
            }
            case VULNERABILIDAD -> {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 2.5); p.lineTo(20, 6); p.lineTo(20, 12.2);
                p.curveTo(20, 17.2, 16.2, 20.2, 12, 22);
                p.curveTo(7.8, 20.2, 4, 17.2, 4, 12.2); p.lineTo(4, 6); p.closePath();
                g2.draw(p);
                Path2D crack = new Path2D.Double();
                crack.moveTo(13.5, 6.5); crack.lineTo(10, 12.3); crack.lineTo(13.5, 13.2); crack.lineTo(10, 18.5);
                g2.draw(crack);
            }
            case DOCUMENTO -> {
                Path2D p = new Path2D.Double();
                p.moveTo(6, 2.5); p.lineTo(14.5, 2.5); p.lineTo(19, 7); p.lineTo(19, 21.5); p.lineTo(6, 21.5); p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Double(14.5, 2.5, 14.5, 7));
                g2.draw(new Line2D.Double(14.5, 7, 19, 7));
                g2.draw(new Line2D.Double(9, 12, 16, 12));
                g2.draw(new Line2D.Double(9, 15.5, 16, 15.5));
                g2.draw(new Line2D.Double(9, 19, 13, 19));
            }
            case CARPETA -> {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 7);
                p.lineTo(3, 20);
                p.lineTo(21, 20);
                p.lineTo(21, 9.5);
                p.lineTo(11.6, 9.5);
                p.lineTo(9.6, 6.8);
                p.lineTo(3, 6.8);
                p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Double(3, 12, 21, 12));
            }
            case LIMPIAR -> {
                g2.draw(new RoundRectangle2D.Double(4, 12, 12, 6, 2, 2));
                g2.draw(new Line2D.Double(16, 12, 21, 7));
                g2.draw(new Line2D.Double(8, 12, 12, 5));
                g2.draw(new Line2D.Double(12, 5, 16, 9));
            }
            case CONSOLA -> {
                g2.draw(new RoundRectangle2D.Double(2.5, 4, 19, 16, 2.5, 2.5));
                g2.draw(new Path2D.Double() {{ moveTo(6, 9); lineTo(9, 12); lineTo(6, 15); }});
                g2.draw(new Line2D.Double(12, 16, 17, 16));
            }
            case UBICACION -> {
                g2.draw(new Ellipse2D.Double(7, 7, 10, 10));
                g2.draw(new Line2D.Double(12, 2, 12, 6));
                g2.draw(new Line2D.Double(12, 18, 12, 22));
                g2.draw(new Line2D.Double(2, 12, 6, 12));
                g2.draw(new Line2D.Double(18, 12, 22, 12));
                g2.fill(new Ellipse2D.Double(11, 11, 2, 2));
            }
            case MAS -> {
                g2.draw(new Line2D.Double(5, 12, 19, 12));
                g2.draw(new Line2D.Double(12, 5, 12, 19));
            }
            case MENOS -> g2.draw(new Line2D.Double(5, 12, 19, 12));
            case BUSCAR -> {
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 12, 12));
                g2.draw(new Line2D.Double(14.5, 14.5, 20.8, 20.8));
            }
            case PANEL -> {
                g2.draw(new RoundRectangle2D.Double(3, 4, 18, 16, 2, 2));
                g2.draw(new Line2D.Double(9, 4, 9, 20));
                g2.draw(new Line2D.Double(12.5, 8, 17.5, 8));
                g2.draw(new Line2D.Double(12.5, 12, 17.5, 12));
            }
        }
        g2.dispose();
    }

    /** Color de acento asociado al tipo de red, usado en la marca y estados. */
    public static Color acentoRed(TipoRed tipo) {
        return tipo == TipoRed.ELECTRICA ? Tema.ADVERTENCIA : Tema.ACENTO;
    }
}

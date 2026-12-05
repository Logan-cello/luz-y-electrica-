package redes.ui.vista;

import redes.ui.Tema;
import redes.ui.componentes.Boton;
import redes.ui.componentes.Iconos;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Mensajes y confirmaciones propios, sin JOptionPane de apariencia nativa. */
public final class DialogoMensaje {
    public enum Nivel { INFO, EXITO, ADVERTENCIA, ERROR }

    private DialogoMensaje() { }

    public static void mostrar(Component padre, String titulo, String mensaje, Nivel nivel) {
        crear(padre, titulo, mensaje, nivel, false);
    }

    public static boolean confirmar(Component padre, String titulo, String mensaje, Nivel nivel) {
        return crear(padre, titulo, mensaje, nivel, true);
    }

    private static boolean crear(Component padre, String titulo, String mensaje, Nivel nivel, boolean confirmar) {
        Window owner = padre instanceof Window w ? w : SwingUtilities.getWindowAncestor(padre);
        DialogoBase d = new DialogoBase(owner, titulo, confirmar ? "Confirma la operación" : "Aviso del sistema",
                true, 470, 220);
        Color color = switch (nivel) {
            case INFO -> Tema.ACENTO;
            case EXITO -> Tema.EXITO;
            case ADVERTENCIA -> Tema.ADVERTENCIA;
            case ERROR -> Tema.PELIGRO;
        };
        Iconos.Glifo glifo = switch (nivel) {
            case INFO -> Iconos.Glifo.INFO;
            case EXITO -> Iconos.Glifo.EXITO;
            case ADVERTENCIA -> Iconos.Glifo.FALLA;
            case ERROR -> Iconos.Glifo.FALLA;
        };
        JPanel fila = new JPanel(new BorderLayout(16, 0));
        fila.setOpaque(false);
        JLabel icono = new JLabel(Iconos.icono(glifo, color, 34));
        icono.setVerticalAlignment(SwingConstants.TOP);
        fila.add(icono, BorderLayout.WEST);

        JTextArea texto = new JTextArea(mensaje);
        texto.setEditable(false);
        texto.setOpaque(false);
        texto.setForeground(Tema.TEXTO_MEDIO);
        texto.setFont(Tema.fuente(Font.PLAIN, 12f));
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setBorder(new EmptyBorder(4, 0, 0, 0));
        texto.setColumns(34);
        fila.add(texto, BorderLayout.CENTER);
        d.contenido().add(fila, BorderLayout.CENTER);

        boolean[] resultado = {false};
        if (confirmar) {
            Boton cancelar = new Boton("Cancelar", null, Boton.Variante.FANTASMA);
            cancelar.addActionListener(e -> d.cerrar());
            Boton aceptar = new Boton("Continuar", null, Boton.Variante.PRIMARIO);
            aceptar.addActionListener(e -> { resultado[0] = true; d.cerrar(); });
            d.pie().add(cancelar);
            d.pie().add(aceptar);
        } else {
            Boton aceptar = new Boton("Entendido", null, Boton.Variante.PRIMARIO);
            aceptar.addActionListener(e -> d.cerrar());
            d.pie().add(aceptar);
        }
        d.abrir();
        return resultado[0];
    }
}

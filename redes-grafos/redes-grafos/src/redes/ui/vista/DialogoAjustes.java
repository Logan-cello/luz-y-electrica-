package redes.ui.vista;

import redes.modelo.Red;
import redes.ui.Formato;
import redes.ui.Tema;
import redes.ui.componentes.*;
import redes.ui.layout.PilaLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Path;
import java.util.function.Consumer;

/** Parámetros de simulación y preferencias visuales de la sesión. */
public final class DialogoAjustes extends DialogoBase {
    public DialogoAjustes(Window owner, Red red, Path ruta, boolean animaciones, boolean etiquetas,
                          Consumer<Boolean> alCambiarAnimaciones, Consumer<Boolean> alCambiarEtiquetas,
                          Runnable reorganizar) {
        super(owner, "Ajustes de la red", "Parámetros del modelo y presentación del mapa", true, 610, 560);

        JPanel raiz = new JPanel();
        raiz.setOpaque(false);
        raiz.setLayout(new PilaLayout());

        Tarjeta datos = new Tarjeta();
        datos.setLayout(new PilaLayout());
        datos.setAcento(Tema.ACENTO);
        datos.add(titulo("PARÁMETROS DE SIMULACIÓN"));
        datos.add(Box.createVerticalStrut(9));
        if (red == null) {
            datos.add(texto("No hay una red cargada.", Tema.TEXTO_TENUE));
        } else {
            datos.add(fila("Red", red.nombre(), Tema.TEXTO));
            datos.add(fila("Tipo de servicio", red.tipo().name(), Tema.ACENTO));
            datos.add(fila("Unidades", red.tipo().unidadFlujo() + " / " + red.tipo().unidadCarga(), Tema.TEXTO_MEDIO));
            datos.add(fila("Distancia máxima", red.distanciaMaxima() == Double.POSITIVE_INFINITY
                    ? "Sin límite" : Formato.num(red.distanciaMaxima()) + " m", Tema.TEXTO_MEDIO));
            datos.add(fila("Presión / tensión mínima", Formato.num(red.presionMinima()) + " " + red.tipo().unidadCarga(), Tema.TEXTO_MEDIO));
            datos.add(fila("Decaimiento por unidad", Formato.num(red.decaimientoPorUnidad(), 3) + " / m", Tema.TEXTO_MEDIO));
            datos.add(fila("Archivo", ruta == null ? "—" : ruta.getFileName().toString(), Tema.TEXTO_TENUE));
        }
        raiz.add(datos);
        raiz.add(Box.createVerticalStrut(10));

        Tarjeta vista = new Tarjeta();
        vista.setLayout(new PilaLayout());
        vista.setAcento(Tema.VIOLETA);
        vista.add(titulo("PRESENTACIÓN"));
        vista.add(Box.createVerticalStrut(8));
        vista.add(filaInterruptor("Animar selección y transiciones", animaciones, alCambiarAnimaciones));
        vista.add(Box.createVerticalStrut(4));
        vista.add(filaInterruptor("Mostrar etiquetas de nodos", etiquetas, alCambiarEtiquetas));
        vista.add(Box.createVerticalStrut(8));
        vista.add(texto("Estas preferencias se aplican solo a la sesión actual y no modifican los datos de la red.", Tema.TEXTO_TENUE));
        raiz.add(vista);
        raiz.add(Box.createVerticalStrut(10));

        Tarjeta sobre = new Tarjeta();
        sobre.setLayout(new PilaLayout());
        sobre.setAcento(Tema.BORDE);
        sobre.add(titulo("SOBRE ESTA APLICACIÓN"));
        sobre.add(Box.createVerticalStrut(6));
        sobre.add(texto("NEXO convierte el proyecto académico de redes-grafos en una consola visual. "
                + "Modelo, carga, algoritmos y consola original se conservan sin dependencias externas.", Tema.TEXTO_MEDIO));
        raiz.add(sobre);
        contenido().add(raiz, BorderLayout.NORTH);

        Boton cerrar = new Boton("Cerrar", null, Boton.Variante.FANTASMA);
        cerrar.addActionListener(e -> cerrar());
        pie().add(cerrar);
        if (red != null) {
            Boton reorganizarBtn = new Boton("Reorganizar mapa", Iconos.Glifo.REORGANIZAR, Boton.Variante.PRIMARIO);
            reorganizarBtn.addActionListener(e -> { if (reorganizar != null) reorganizar.run(); });
            pie().add(reorganizarBtn);
        }
    }

    private JLabel titulo(String s) {
        JLabel l = new JLabel(s);
        l.setFont(Tema.fuente(Font.BOLD, 8.8f));
        l.setForeground(Tema.TEXTO_TENUE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setHorizontalAlignment(SwingConstants.LEFT);
        return l;
    }

    private JLabel texto(String s, Color color) {
        return new TextoHtml(s, 10.2f, color);
    }

    private JComponent fila(String etiqueta, String valor, Color color) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(2, 0, 2, 0));
        JLabel e = new JLabel(etiqueta);
        e.setFont(Tema.fuente(Font.PLAIN, 10.3f));
        e.setForeground(Tema.TEXTO_TENUE);
        JLabel v = new JLabel(valor);
        v.setFont(Tema.fuente(Font.BOLD, 10.3f));
        v.setForeground(color);
        v.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(e, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);
        return p;
    }

    private JComponent filaInterruptor(String texto, boolean valor, Consumer<Boolean> cambio) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(3, 0, 3, 0));
        JLabel t = new JLabel(texto);
        t.setFont(Tema.fuente(Font.PLAIN, 10.7f));
        t.setForeground(Tema.TEXTO_MEDIO);
        Interruptor i = new Interruptor(valor);
        i.setAlCambiar(cambio);
        p.add(t, BorderLayout.CENTER);
        p.add(i, BorderLayout.EAST);
        return p;
    }
}

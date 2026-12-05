package redes.ui.vista;

import redes.ui.Tema;
import redes.ui.componentes.Boton;
import redes.ui.componentes.Iconos;
import redes.ui.componentes.TextoHtml;
import redes.ui.layout.PilaLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Guía integrada: uso del mapa, operaciones, atajos y alcance de los algoritmos. */
public final class DialogoAyuda extends DialogoBase {
    public DialogoAyuda(Window owner) {
        super(owner, "Centro de ayuda", "NEXO · monitor de redes de servicio", true, 720, 650);
        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new PilaLayout());
        contenido.setBorder(new EmptyBorder(2, 4, 8, 10));

        intro(contenido);
        seccion(contenido, "El mapa es la red real",
                "Cada círculo representa un nodo del grafo y cada línea una conexión con longitud y capacidad. "
                        + "Los iconos distinguen fuente, distribución, subestación y dispositivo consumidor. "
                        + "Mover un nodo solo cambia su posición visual: la topología, los algoritmos y las fallas no se alteran.");
        seccion(contenido, "Vistas de análisis",
                "General: topología y estado. Servicio: cobertura y presión residual. Fallas: componentes fuera de servicio "
                        + "y dispositivos afectados. Flujo: entrega de capacidad por dispositivo. Vulnerabilidad: puentes y puntos "
                        + "de articulación detectados por Tarjan. La leyenda del mapa indica qué significa cada color.");
        seccion(contenido, "Operaciones disponibles",
                "Registra una falla desde la cabecera o desde el panel de detalle de un nodo o conexión. Repara componentes "
                        + "averiados con el botón Reparar o desde el mismo detalle. En «Red» puedes cargar otro archivo, agregar "
                        + "nodos y conexiones o limpiar todas las fallas. El botón Análisis abre las cinco vistas de resultados; "
                        + "el botón Plan abre directamente el plan priorizado (también en el panel lateral y con Ctrl+P).");
        seccion(contenido, "Cómo interactuar",
                "Clic: seleccionar · Rueda: zoom · Arrastrar el fondo: desplazar · Arrastrar un nodo: reubicarlo · "
                        + "Doble clic: enfocar · R: reorganizar · 0: ajustar · + / −: zoom · Ctrl+P: plan · Esc: quitar selección.");
        seccion(contenido, "Alcance de los cálculos",
                "Servicio usa un Dijkstra multi-fuente que maximiza presión. El plan de reparación es una heurística voraz "
                        + "y no garantiza el óptimo global. Vulnerabilidad analiza el diseño sin fallas. FlujoCapacidad usa "
                        + "Edmonds–Karp y solo incluye dispositivos conectados. Los costos de reparación son valores de comparación.");
        seccion(contenido, "Datos y persistencia",
                "El programa no guarda cambios en el archivo de datos. Al cerrar la sesión, las fallas, nodos y conexiones "
                        + "agregados se pierden. Para conservar una red, edita su archivo de texto y vuelve a cargarlo.");
        JScrollPane scroll = Tema.scroll(contenido);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDE_SUAVE));
        scroll.getViewport().setBackground(Tema.FONDO);
        contenido().add(scroll, BorderLayout.CENTER);
        Boton cerrar = new Boton("Entendido", null, Boton.Variante.PRIMARIO);
        cerrar.addActionListener(e -> cerrar());
        pie().add(cerrar);
    }

    private void intro(JPanel p) {
        JPanel caja = new JPanel(new BorderLayout(14, 0));
        caja.setOpaque(false);
        caja.setBorder(new EmptyBorder(2, 2, 16, 2));
        JLabel icono = new JLabel(Iconos.icono(Iconos.Glifo.RED, Tema.ACENTO, 40));
        caja.add(icono, BorderLayout.WEST);
        caja.add(new TextoHtml("Explora la red, registra fallas y consulta los resultados de los algoritmos "
                + "sin salir de la aplicación. Todos los cálculos se ejecutan sobre el modelo real del proyecto.",
                11.5f, Tema.TEXTO_MEDIO), BorderLayout.CENTER);
        p.add(caja);
    }

    private void seccion(JPanel p, String titulo, String texto) {
        JLabel cabecera = new JLabel(titulo);
        cabecera.setFont(Tema.fuente(Font.BOLD, 12.5f));
        cabecera.setForeground(Tema.ACENTO);
        cabecera.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.setHorizontalAlignment(SwingConstants.LEFT);
        cabecera.setBorder(new EmptyBorder(9, 0, 1, 0));
        p.add(cabecera);

        JLabel cuerpo = new TextoHtml(texto, 10.8f, Tema.TEXTO_MEDIO);
        cuerpo.setBorder(new EmptyBorder(3, 2, 10, 2));
        p.add(cuerpo);
    }
}

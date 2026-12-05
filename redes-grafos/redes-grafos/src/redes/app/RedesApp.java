package redes.app;

import redes.ui.Tema;
import redes.ui.vista.VistaPrincipal;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;

/** Arranque de la interfaz gráfica Swing y comprobación de disponibilidad de escritorio. */
public final class RedesApp {
    private RedesApp() { }

    /** Indica si el sistema puede abrir ventanas; en entornos headless se usa la consola. */
    public static boolean disponible() {
        return !GraphicsEnvironment.isHeadless();
    }

    /**
     * Abre la ventana principal en el hilo de eventos de Swing.
     * La ruta puede ser {@code null}: en ese caso la aplicación arranca sin red y permite cargarla.
     */
    public static void abrir(Path redInicial) {
        if (!disponible()) {
            throw new IllegalStateException("No hay un entorno gráfico disponible");
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Se conserva el look and feel por defecto; el tema oscuro se instala igualmente.
        }
        Tema.instalar();
        SwingUtilities.invokeLater(() -> {
            VistaPrincipal ventana = new VistaPrincipal(redInicial);
            ventana.setVisible(true);
        });
    }
}

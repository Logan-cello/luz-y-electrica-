package redes.ui.vista;

import redes.modelo.Arista;
import redes.modelo.Nodo;
import redes.modelo.Red;
import redes.ui.*;
import redes.ui.componentes.Iconos;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Ventana principal: compone la cabecera, el mapa interactivo, los paneles de contexto
 * y la barra de estado, y conecta la interfaz con {@link ControladorRed}.
 */
public final class VistaPrincipal extends JFrame
        implements ControladorRed.Observador,
        BarraSuperior.Acciones,
        PanelLateral.Acciones,
        PanelContexto.Acciones,
        PanelMapa.Escucha {

    private final ControladorRed controlador = new ControladorRed(this);
    private final PanelMapa mapa = new PanelMapa();
    private final PanelLateral lateral = new PanelLateral(this);
    private final PanelContexto contexto = new PanelContexto(this);
    private final BarraSuperior superior = new BarraSuperior(this);
    private final BarraEstado estado = new BarraEstado();

    private Seleccion seleccion = Seleccion.VACIA;
    private ModoVista modo = ModoVista.GENERAL;
    private double zoom = 1;
    private boolean animaciones = true;
    private boolean etiquetas = true;
    private DialogoAnalisis analisisDialogo;

    public VistaPrincipal(Path redInicial) {
        super("NEXO · Monitor de redes de servicio");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 640));
        setBackground(Tema.FONDO);
        setLayout(new BorderLayout());
        setIconImage(crearIcono());

        JPanel contenido = new JPanel(new BorderLayout(13, 0));
        contenido.setBackground(Tema.FONDO);
        contenido.setBorder(new EmptyBorder(10, 16, 8, 16));

        JPanel marcoMapa = new JPanel(new BorderLayout());
        marcoMapa.setBackground(Tema.SUPERFICIE);
        marcoMapa.setBorder(BorderFactory.createLineBorder(Tema.BORDE_SUAVE));
        mapa.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        mapa.setEscucha(this);
        marcoMapa.add(mapa, BorderLayout.CENTER);

        contenido.add(lateral, BorderLayout.WEST);
        contenido.add(marcoMapa, BorderLayout.CENTER);
        contenido.add(contexto, BorderLayout.EAST);

        add(superior, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);
        add(estado, BorderLayout.SOUTH);

        contexto.actualizar(null, null, Seleccion.VACIA);
        estado.actualizar(null, null, modo, zoom);
        instalarAtajos();
        ajustarVentana();

        if (redInicial != null && Files.isRegularFile(redInicial)) {
            controlador.cargar(redInicial.toAbsolutePath().normalize());
        } else if (redInicial != null) {
            estado.notificar("No se encontró el archivo " + redInicial.getFileName()
                    + ". Usa «Red → Cargar red» para elegir otra red.", ControladorRed.Nivel.ADVERTENCIA);
        } else {
            estado.notificar("Sin red cargada. Usa «Red → Cargar red» para comenzar.",
                    ControladorRed.Nivel.INFO);
        }
    }

    // ------------------------------------------------------------------ ventana

    private void ajustarVentana() {
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int ancho = Math.min(1460, pantalla.width - 40);
        int alto = Math.min(910, pantalla.height - 20);
        setSize(Math.max(1100, ancho), Math.max(640, alto));
        setLocationRelativeTo(null);
    }

    private Image crearIcono() {
        BufferedImage imagen = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = imagen.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.SUPERFICIE);
        g2.fillRoundRect(2, 2, 60, 60, 18, 18);
        g2.setColor(Tema.alfa(Tema.ACENTO, 90));
        g2.drawRoundRect(2, 2, 59, 59, 18, 18);
        Iconos.dibujar(g2, Iconos.Glifo.RED, 15, 15, 34, Tema.ACENTO);
        g2.dispose();
        return imagen;
    }

    private void instalarAtajos() {
        JRootPane raiz = getRootPane();
        InputMap im = raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = raiz.getActionMap();
        int ctrl = InputEvent.CTRL_DOWN_MASK;

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_O, ctrl), "cargar");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, ctrl), "falla");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, ctrl), "reparar");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, ctrl), "analisis");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, ctrl), "plan");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "ayuda");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "limpiar");
        am.put("cargar", accion(this::cargarRed));
        am.put("falla", accion(this::nuevaFalla));
        am.put("reparar", accion(this::reparar));
        am.put("analisis", accion(this::abrirAnalisis));
        am.put("plan", accion(this::abrirPlan));
        am.put("ayuda", accion(this::ayuda));
        am.put("limpiar", accion(this::limpiarSeleccion));
        ModoVista[] modos = ModoVista.values();
        for (int i = 0; i < modos.length; i++) {
            ModoVista m = modos[i];
            String clave = "modo" + i;
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, ctrl), clave);
            am.put(clave, accion(() -> mapa.setModo(m)));
        }
    }

    private static AbstractAction accion(Runnable r) {
        return new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { r.run(); }
        };
    }

    // ------------------------------------------------------------- observador

    @Override public void redDisponible(Red red, AnalisisRed analisis, Path ruta, boolean primeraCarga) {
        sanearSeleccion(red);
        mapa.setRed(red, analisis);
        mapa.setSeleccionExterna(seleccion, false);
        superior.actualizar(red, analisis, ruta);
        lateral.actualizar(red, analisis, modo);
        contexto.actualizar(red, analisis, seleccion);
        estado.actualizar(red, analisis, modo, zoom);
        if (analisisDialogo != null && analisisDialogo.isDisplayable())
            analisisDialogo.actualizar(red, analisis);
        setTitle("NEXO · " + red.nombre() + " — Monitor de redes");
        if (primeraCarga) SwingUtilities.invokeLater(mapa::ajustarVista);
    }

    @Override public void ocupado(boolean ocupado, String mensaje) {
        estado.ocupado(ocupado, mensaje);
        mapa.setCargando(ocupado, mensaje);
        setCursor(Cursor.getPredefinedCursor(ocupado ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    @Override public void notificar(String mensaje, ControladorRed.Nivel nivel) {
        estado.notificar(mensaje, nivel);
    }

    // --------------------------------------------------------------- acciones

    @Override public void cargarRed() {
        if (controlador.ocupado()) {
            estado.notificar("Espera a que termine el cálculo en curso.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        DialogoCargar dialogo = new DialogoCargar(this, controlador.ruta());
        dialogo.abrir();
        Path elegida = dialogo.resultado();
        if (elegida == null) return;
        seleccion = Seleccion.VACIA;
        mapa.setSeleccionExterna(Seleccion.VACIA, false);
        contexto.actualizar(controlador.red(), controlador.analisis(), Seleccion.VACIA);
        controlador.cargar(elegida);
    }

    @Override public void nuevaFalla() {
        Red red = controlador.red();
        if (red == null) {
            estado.notificar("Primero carga una red.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        if (controlador.ocupado()) {
            estado.notificar("Hay un cálculo en curso. Intenta de nuevo en un instante.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        DialogoFalla dialogo = new DialogoFalla(this, red, seleccion, false);
        dialogo.abrir();
        Seleccion resultado = dialogo.resultado();
        if (resultado.vacia()) return;
        if (resultado.tipo() == Seleccion.Tipo.NODO) controlador.registrarFallaNodo(resultado.id());
        else controlador.registrarFallaArista(resultado.id());
        seleccionarGlobal(resultado, true);
    }

    @Override public void reparar() {
        Red red = controlador.red();
        if (red == null) {
            estado.notificar("Primero carga una red.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        if (red.escenario().totalFallas() == 0) {
            estado.notificar("La red no tiene fallas activas.", ControladorRed.Nivel.INFO);
            return;
        }
        if (controlador.ocupado()) {
            estado.notificar("Hay un cálculo en curso. Intenta de nuevo en un instante.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        DialogoFalla dialogo = new DialogoFalla(this, red, seleccion, true);
        dialogo.abrir();
        Seleccion resultado = dialogo.resultado();
        if (resultado.vacia()) return;
        controlador.reparar(resultado.id());
        seleccionarGlobal(resultado, true);
    }

    @Override public void abrirPlan() {
        abrirAnalisis(PestanaAnalisis.PLAN);
    }

    @Override public void abrirAnalisis() {
        PestanaAnalisis pestana = switch (modo) {
            case SERVICIO -> PestanaAnalisis.SERVICIO;
            case FALLAS -> PestanaAnalisis.AFECTADOS;
            case FLUJO -> PestanaAnalisis.CAPACIDAD;
            case VULNERABILIDAD -> PestanaAnalisis.VULNERABILIDAD;
            case GENERAL -> PestanaAnalisis.SERVICIO;
        };
        abrirAnalisis(pestana);
    }

    @Override public void abrirAnalisis(PestanaAnalisis pestana) {
        Red red = controlador.red();
        AnalisisRed analisis = controlador.analisis();
        if (red == null || analisis == null) {
            estado.notificar("Primero carga una red para ejecutar los análisis.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        if (analisisDialogo != null && analisisDialogo.isDisplayable()) {
            analisisDialogo.actualizar(red, analisis);
            if (pestana != null) analisisDialogo.mostrar(pestana);
            analisisDialogo.toFront();
            return;
        }
        analisisDialogo = new DialogoAnalisis(this, red, analisis, s -> {
            cerrarAnalisis();
            seleccionarGlobal(s, true);
        });
        DialogoAnalisis creado = analisisDialogo;
        creado.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                if (analisisDialogo == creado) analisisDialogo = null;
            }
        });
        if (pestana != null) creado.mostrar(pestana);
        creado.abrir();
    }

    private void cerrarAnalisis() {
        if (analisisDialogo == null) return;
        DialogoAnalisis d = analisisDialogo;
        analisisDialogo = null;
        d.cerrar();
    }

    @Override public void ayuda() {
        new DialogoAyuda(this).abrir();
    }

    @Override public void ajustes() {
        new DialogoAjustes(this, controlador.red(), controlador.ruta(), animaciones, etiquetas,
                valor -> {
                    animaciones = valor;
                    mapa.setAnimaciones(valor);
                },
                valor -> {
                    etiquetas = valor;
                    mapa.setEtiquetas(valor);
                },
                mapa::reorganizar).abrir();
    }

    @Override public void agregarNodo() {
        Red red = controlador.red();
        if (red == null) {
            estado.notificar("Primero carga una red.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        if (controlador.ocupado()) {
            estado.notificar("Hay un cálculo en curso. Intenta de nuevo en un instante.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        Nodo nodo = DialogoComponente.pedirNodo(this, red, seleccion);
        if (nodo == null) return;
        controlador.agregarNodo(nodo);
        seleccion = Seleccion.nodo(nodo.id());
    }

    @Override public void agregarArista() {
        Red red = controlador.red();
        if (red == null) {
            estado.notificar("Primero carga una red.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        if (controlador.ocupado()) {
            estado.notificar("Hay un cálculo en curso. Intenta de nuevo en un instante.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        Arista arista = DialogoComponente.pedirArista(this, red, seleccion);
        if (arista == null) return;
        controlador.agregarArista(arista);
        seleccion = Seleccion.arista(arista.id());
    }

    @Override public void limpiarFallas() {
        Red red = controlador.red();
        if (red == null) {
            estado.notificar("Primero carga una red.", ControladorRed.Nivel.ADVERTENCIA);
            return;
        }
        int total = red.escenario().totalFallas();
        if (total == 0) {
            estado.notificar("La red no tiene fallas registradas.", ControladorRed.Nivel.INFO);
            return;
        }
        if (!DialogoMensaje.confirmar(this, "Limpiar todas las fallas",
                "Se repararán " + Formato.plural(total, "componente", "componentes")
                        + " y se recalculará la simulación. Esta acción no modifica el archivo de datos.",
                DialogoMensaje.Nivel.ADVERTENCIA)) return;
        controlador.limpiarFallas();
    }

    // ------------------------------------------------------ panel lateral

    @Override public void seleccionar(Seleccion seleccion) {
        seleccionarGlobal(seleccion, true);
    }

    @Override public void abrirAnalisis(PestanaAnalisis pestana, ModoVista modo) {
        if (modo != null) mapa.setModo(modo);
        abrirAnalisis(pestana);
    }

    // ----------------------------------------------------- panel contexto

    @Override public void registrarFallaNodo(String id) {
        controlador.registrarFallaNodo(id);
    }

    @Override public void repararNodo(String id) {
        controlador.repararNodo(id);
    }

    @Override public void registrarFallaArista(String id) {
        controlador.registrarFallaArista(id);
    }

    @Override public void repararArista(String id) {
        controlador.repararArista(id);
    }

    @Override public void limpiarSeleccion() {
        seleccion = Seleccion.VACIA;
        mapa.setSeleccionExterna(Seleccion.VACIA, false);
        contexto.actualizar(controlador.red(), controlador.analisis(), Seleccion.VACIA);
    }

    // ------------------------------------------------------------ mapa

    @Override public void seleccion(Seleccion seleccion) {
        this.seleccion = seleccion == null ? Seleccion.VACIA : seleccion;
        contexto.actualizar(controlador.red(), controlador.analisis(), this.seleccion);
    }

    @Override public void vistaCambiada(ModoVista modo, double zoom) {
        boolean cambioModo = this.modo != modo;
        this.modo = modo == null ? ModoVista.GENERAL : modo;
        this.zoom = zoom;
        if (cambioModo) lateral.actualizar(controlador.red(), controlador.analisis(), this.modo);
        estado.actualizar(controlador.red(), controlador.analisis(), this.modo, this.zoom);
    }

    // ------------------------------------------------------------ utilidades

    private void seleccionarGlobal(Seleccion s, boolean centrar) {
        seleccion = s == null ? Seleccion.VACIA : s;
        mapa.setSeleccionExterna(seleccion, centrar);
        contexto.actualizar(controlador.red(), controlador.analisis(), seleccion);
    }

    private void sanearSeleccion(Red red) {
        if (seleccion.vacia()) return;
        if (red == null) {
            seleccion = Seleccion.VACIA;
            return;
        }
        boolean existe = seleccion.tipo() == Seleccion.Tipo.NODO
                ? red.grafo().existeNodo(seleccion.id())
                : red.grafo().existeArista(seleccion.id());
        if (!existe) seleccion = Seleccion.VACIA;
    }
}

package redes.ui;

import redes.io.CargadorRed;
import redes.modelo.Arista;
import redes.modelo.Nodo;
import redes.modelo.Red;

import javax.swing.*;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;

/**
 * Coordina las operaciones reales del sistema y publica snapshots de análisis.
 * Las mutaciones se aplican en el EDT; el cálculo de los algoritmos ocurre en SwingWorker.
 */
public final class ControladorRed {
    public enum Nivel { INFO, EXITO, ADVERTENCIA, ERROR }

    public interface Observador {
        void redDisponible(Red red, AnalisisRed analisis, Path ruta, boolean primeraCarga);
        void ocupado(boolean ocupado, String mensaje);
        void notificar(String mensaje, Nivel nivel);
    }

    private record Carga(Red red, AnalisisRed analisis) { }

    private final Observador observador;
    private Red red;
    private Path ruta;
    private AnalisisRed analisis;
    private int generacion;
    private boolean ocupado;

    public ControladorRed(Observador observador) {
        this.observador = observador;
    }

    public Red red() { return red; }
    public AnalisisRed analisis() { return analisis; }
    public Path ruta() { return ruta; }
    public boolean ocupado() { return ocupado; }

    public void cargar(Path archivo) {
        if (ocupado) {
            observador.notificar("Espera a que termine el análisis en curso para cargar otra red.", Nivel.ADVERTENCIA);
            return;
        }
        if (archivo == null) return;
        ocupado = true;
        int gen = ++generacion;
        observador.ocupado(true, "Cargando " + archivo.getFileName() + " y calculando la red…");
        new SwingWorker<Carga, Void>() {
            @Override protected Carga doInBackground() throws Exception {
                Red nueva = CargadorRed.cargar(archivo);
                return new Carga(nueva, AnalisisRed.calcular(nueva));
            }
            @Override protected void done() {
                if (gen != generacion) return;
                try {
                    Carga c = get();
                    boolean primera = red == null;
                    red = c.red();
                    ruta = archivo;
                    analisis = c.analisis();
                    ocupado = false;
                    observador.ocupado(false, "");
                    observador.redDisponible(red, analisis, ruta, primera);
                    observador.notificar("Red «" + red.nombre() + "» cargada: "
                            + red.grafo().nodos().size() + " nodos y " + red.grafo().aristas().size()
                            + " conexiones.", Nivel.EXITO);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    ocupado = false;
                    observador.ocupado(false, "");
                    observador.notificar("No se pudo cargar la red: " + causa(e), Nivel.ERROR);
                }
            }
        }.execute();
    }

    public void registrarFallaNodo(String id) {
        mutar("Falla registrada en el nodo " + id + ".", () -> red.registrarFallaNodo(id));
    }

    public void registrarFallaArista(String id) {
        mutar("Falla registrada en la conexión " + id + ".", () -> red.registrarFallaArista(id));
    }

    public void repararNodo(String id) {
        mutar("Nodo " + id + " reparado.", () -> red.repararNodo(id));
    }

    public void repararArista(String id) {
        mutar("Conexión " + id + " reparada.", () -> red.repararArista(id));
    }

    /** Repara un componente por id, distinguiendo nodo o arista igual que el menú de consola. */
    public void reparar(String id) {
        if (red == null) return;
        if (red.grafo().existeArista(id)) repararArista(id);
        else if (red.grafo().existeNodo(id)) repararNodo(id);
        else observador.notificar("No existe un nodo o conexión con id " + id + ".", Nivel.ERROR);
    }

    public void limpiarFallas() {
        if (red == null) return;
        if (red.escenario().totalFallas() == 0) {
            observador.notificar("La red no tiene fallas registradas.", Nivel.INFO);
            return;
        }
        mutar("Todas las fallas fueron reparadas.", red::limpiarFallas);
    }

    public void agregarNodo(Nodo nodo) {
        mutar("Nodo «" + nodo.nombre() + "» agregado a la red.", () -> red.grafo().agregarNodo(nodo));
    }

    public void agregarArista(Arista arista) {
        mutar("Conexión " + arista.id() + " agregada a la red.", () -> red.grafo().agregarArista(arista));
    }

    private void mutar(String mensajeExito, Runnable cambio) {
        if (red == null) {
            observador.notificar("Primero carga una red.", Nivel.ADVERTENCIA);
            return;
        }
        if (ocupado) {
            observador.notificar("Hay un cálculo en curso. Intenta de nuevo en un instante.", Nivel.ADVERTENCIA);
            return;
        }
        try {
            cambio.run();
        } catch (RuntimeException e) {
            observador.notificar("No se pudo aplicar el cambio: " + causa(e), Nivel.ERROR);
            return;
        }
        recalcular(mensajeExito);
    }

    private void recalcular(String mensajeExito) {
        ocupado = true;
        int gen = ++generacion;
        observador.ocupado(true, "Actualizando análisis de servicio, fallas, flujo y vulnerabilidad…");
        Red actual = red;
        new SwingWorker<AnalisisRed, Void>() {
            @Override protected AnalisisRed doInBackground() {
                return AnalisisRed.calcular(actual);
            }
            @Override protected void done() {
                if (gen != generacion) return;
                try {
                    analisis = get();
                    ocupado = false;
                    observador.ocupado(false, "");
                    observador.redDisponible(actual, analisis, ruta, false);
                    observador.notificar(mensajeExito, Nivel.EXITO);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    ocupado = false;
                    observador.ocupado(false, "");
                    observador.notificar("El cambio se aplicó, pero el análisis falló: " + causa(e), Nivel.ERROR);
                }
            }
        }.execute();
    }

    private static String causa(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) t = t.getCause();
        String m = t.getMessage();
        return (m == null || m.isBlank()) ? t.getClass().getSimpleName() : m;
    }
}

package redes.app;

import redes.io.CargadorRed;
import redes.modelo.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Punto de entrada del proyecto.
 *
 *   java -cp out redes.app.Main [archivo]              → interfaz gráfica (por defecto)
 *   java -cp out redes.app.Main --consola [archivo]    → menú interactivo original
 *   java -cp out redes.app.Main --demo [archivo]       → salida automática sobre datos de prueba
 *
 * Si no hay un entorno gráfico, la aplicación cae de forma ordenada al menú de consola.
 */
public final class Main {
    private static final String ARCHIVO_DEFECTO = "datos/red_agua.txt";

    public static void main(String[] args) {
        // Salida en UTF-8 para que tildes y símbolos se vean igual en cualquier consola.
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));

        boolean demo = false;
        boolean consola = false;
        boolean ayuda = false;
        String rutaArg = null;

        for (String a : args) {
            switch (a) {
                case "--demo" -> demo = true;
                case "--consola" -> consola = true;
                case "--gui" -> consola = false;
                case "--ayuda", "-h", "--help" -> ayuda = true;
                default -> {
                    if (a.startsWith("-")) {
                        System.err.println("Opción desconocida: " + a);
                        uso();
                        return;
                    }
                    rutaArg = a;
                }
            }
        }
        if (ayuda) {
            uso();
            return;
        }

        Path ruta = resolver(rutaArg);
        if (demo) {
            ejecutarDemo(ruta);
            return;
        }
        if (consola || !RedesApp.disponible()) {
            if (!consola)
                System.out.println("No hay un entorno gráfico disponible; se inicia el menú de consola.");
            ejecutarConsola(ruta);
            return;
        }
        RedesApp.abrir(ruta);
    }

    private static Path resolver(String rutaArg) {
        if (rutaArg != null && !rutaArg.isBlank())
            return Path.of(rutaArg).toAbsolutePath().normalize();
        for (String candidata : List.of(ARCHIVO_DEFECTO,
                "redes-grafos/datos/red_agua.txt",
                "redes-grafos/redes-grafos/datos/red_agua.txt")) {
            Path p = Path.of(candidata).toAbsolutePath().normalize();
            if (Files.isRegularFile(p)) return p;
        }
        return null;
    }

    private static void ejecutarDemo(Path ruta) {
        Red red = cargar(ruta);
        if (red == null) return;
        MapaRed.mostrar(red);
        Reportes.resumen(red);
        Reportes.afectados(red);
        Reportes.plan(red);
        Reportes.vulnerabilidad(red);
        Reportes.capacidad(red);
    }

    private static void ejecutarConsola(Path ruta) {
        Red red = cargar(ruta);
        if (red == null) return;
        MapaRed.mostrar(red);
        menu(red);
    }

    private static Red cargar(Path ruta) {
        if (ruta == null) {
            System.err.println("No se encontró una red para cargar. Indica la ruta de un archivo .txt.");
            return null;
        }
        try {
            return CargadorRed.cargar(ruta);
        } catch (IOException e) {
            System.err.println("No se pudo leer «" + ruta + "»: " + e.getMessage());
            return null;
        } catch (RuntimeException e) {
            System.err.println("Formato de red inválido en «" + ruta + "»: " + e.getMessage());
            return null;
        }
    }

    private static void uso() {
        System.out.println("""
                NEXO · monitor de redes de servicio

                Uso:
                  java -cp out redes.app.Main [archivo]              Abre la interfaz gráfica.
                  java -cp out redes.app.Main --consola [archivo]    Menú de consola original.
                  java -cp out redes.app.Main --demo [archivo]       Reporte automático completo.
                  java -cp out redes.app.Main --ayuda                Muestra esta ayuda.

                Sin archivo se usa datos/red_agua.txt cuando existe.""");
    }

    private static void menu(Red red) {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("""

                    ===== GESTIÓN DE REDES DE SERVICIOS =====
                     1) Resumen de la red          6) Reparar componente
                     2) Agregar nodo               7) Dispositivos afectados
                     3) Agregar arista             8) Plan de reparación
                     4) Registrar falla de nodo    9) Análisis de vulnerabilidad
                     5) Registrar falla de arista 10) Simulación de capacidad
                    11) Mostrar mapa de la red
                     0) Salir""");
            System.out.print("Opción: ");
            if (!in.hasNextLine()) return;
            String op = in.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> Reportes.resumen(red);
                    case "2" -> {
                        String id = leer(in, "id");
                        TipoNodo t = TipoNodo.valueOf(leer(in, "tipo (FUENTE|DISTRIBUCION|SUBESTACION|DISPOSITIVO)").toUpperCase());
                        red.grafo().agregarNodo(new Nodo(id, t, leer(in, "nombre"),
                                num(in, "capacidad (0 = sin límite)"), num(in, "consumo"),
                                num(in, "carga inicial (solo fuentes)")));
                    }
                    case "3" -> red.grafo().agregarArista(new Arista(leer(in, "id"), leer(in, "origen"),
                            leer(in, "destino"), num(in, "capacidad (0 = sin límite)"), num(in, "longitud")));
                    case "4" -> red.registrarFallaNodo(leer(in, "id del nodo"));
                    case "5" -> red.registrarFallaArista(leer(in, "id de la arista"));
                    case "6" -> {
                        String id = leer(in, "id (nodo o arista)");
                        if (red.grafo().existeArista(id)) red.repararArista(id); else red.repararNodo(id);
                    }
                    case "7" -> Reportes.afectados(red);
                    case "8" -> Reportes.plan(red);
                    case "9" -> Reportes.vulnerabilidad(red);
                    case "10" -> Reportes.capacidad(red);
                    case "11" -> MapaRed.mostrar(red);
                    case "0" -> { return; }
                    default -> System.out.println("Opción no válida");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static String leer(Scanner in, String campo) {
        System.out.print("  " + campo + ": ");
        return in.nextLine().trim();
    }

    private static double num(Scanner in, String campo) { return Double.parseDouble(leer(in, campo)); }
}

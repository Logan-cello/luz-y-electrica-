package redes.ui.layout;

import redes.modelo.Arista;
import redes.modelo.Nodo;
import redes.modelo.Red;

import java.awt.geom.Point2D;
import java.util.*;

/**
 * Layout jerárquico determinista: columnas por distancia topológica a las fuentes y
 * orden vertical por baricentro para reducir cruces. Solo calcula posiciones visuales;
 * nunca modifica el grafo.
 */
public final class DisposicionGrafo {
    private static final double X = 250;
    private static final double Y = 118;

    private DisposicionGrafo() { }

    public static Map<String, Point2D.Double> calcular(Red red) {
        List<String> ids = red.grafo().nodos().stream().map(Nodo::id).toList();
        Map<String, List<String>> vecinos = new LinkedHashMap<>();
        for (String id : ids) vecinos.put(id, new ArrayList<>());
        for (Arista a : red.grafo().aristas()) {
            if (!a.origen().equals(a.destino())) {
                vecinos.get(a.origen()).add(a.destino());
                vecinos.get(a.destino()).add(a.origen());
            }
        }

        Map<String, Integer> nivel = new LinkedHashMap<>();
        Deque<String> cola = new ArrayDeque<>();
        for (Nodo f : red.fuentes()) {
            if (!nivel.containsKey(f.id())) {
                nivel.put(f.id(), 0);
                cola.add(f.id());
            }
        }
        recorrer(nivel, cola, vecinos);

        int siguienteNivel = nivel.values().stream().mapToInt(Integer::intValue).max().orElse(-1) + 1;
        while (nivel.size() < ids.size()) {
            String inicio = ids.stream().filter(id -> !nivel.containsKey(id)).findFirst().orElseThrow();
            nivel.put(inicio, siguienteNivel);
            cola.add(inicio);
            recorrer(nivel, cola, vecinos);
            siguienteNivel = nivel.values().stream().mapToInt(Integer::intValue).max().orElse(-1) + 1;
        }

        Map<Integer, List<String>> columnas = new TreeMap<>();
        for (String id : ids) columnas.computeIfAbsent(nivel.get(id), k -> new ArrayList<>()).add(id);

        Map<String, Integer> orden = new HashMap<>();
        for (int i = 0; i < ids.size(); i++) orden.put(ids.get(i), i);

        List<Integer> claves = new ArrayList<>(columnas.keySet());
        for (int pasada = 0; pasada < 8; pasada++) {
            for (int c = 1; c < claves.size(); c++) ordenar(columnas.get(claves.get(c)), columnas.get(claves.get(c - 1)), vecinos, orden);
            for (int c = claves.size() - 2; c >= 0; c--) ordenar(columnas.get(claves.get(c)), columnas.get(claves.get(c + 1)), vecinos, orden);
        }

        Map<String, Point2D.Double> pos = new LinkedHashMap<>();
        for (var entrada : columnas.entrySet()) {
            List<String> fila = entrada.getValue();
            double alto = (fila.size() - 1) * Y;
            for (int i = 0; i < fila.size(); i++) {
                pos.put(fila.get(i), new Point2D.Double(entrada.getKey() * X, i * Y - alto / 2));
            }
        }
        return pos;
    }

    private static void recorrer(Map<String, Integer> nivel, Deque<String> cola, Map<String, List<String>> vecinos) {
        while (!cola.isEmpty()) {
            String u = cola.poll();
            int n = nivel.get(u);
            for (String v : vecinos.get(u)) {
                if (!nivel.containsKey(v)) {
                    nivel.put(v, n + 1);
                    cola.add(v);
                }
            }
        }
    }

    private static void ordenar(List<String> fila, List<String> referencia,
                                Map<String, List<String>> vecinos, Map<String, Integer> orden) {
        Map<String, Integer> posicion = new HashMap<>();
        for (int i = 0; i < referencia.size(); i++) posicion.put(referencia.get(i), i);
        fila.sort(Comparator.comparingDouble((String id) -> {
            double suma = 0;
            int n = 0;
            for (String v : vecinos.get(id)) {
                Integer p = posicion.get(v);
                if (p != null) { suma += p; n++; }
            }
            return n == 0 ? Double.MAX_VALUE : suma / n;
        }).thenComparingInt(orden::get));
    }
}

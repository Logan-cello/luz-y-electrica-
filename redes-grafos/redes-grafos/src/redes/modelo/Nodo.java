package redes.modelo;

import java.util.Objects;

/**
 * Vértice del grafo. Es inmutable: el estado de falla NO vive aquí sino en {@link Escenario},
 * lo que permite simular "qué pasaría si..." sin mutar la red.
 *
 * @param capacidad   flujo máximo que puede atravesar el nodo (o producir, si es fuente). Un valor
 *                    menor o igual a 0 significa "sin límite".
 * @param consumo     demanda exacta del dispositivo final (0 para el resto de nodos).
 * @param cargaInicial presión/tensión de salida (solo relevante para fuentes).
 */
public record Nodo(String id, TipoNodo tipo, String nombre,
                   double capacidad, double consumo, double cargaInicial) {

    public Nodo {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(tipo, "tipo");
        if (id.isBlank()) throw new IllegalArgumentException("El id del nodo no puede ser vacío");
        if (!Double.isFinite(capacidad) || !Double.isFinite(consumo) || !Double.isFinite(cargaInicial))
            throw new IllegalArgumentException("Los valores numéricos del nodo deben ser finitos: " + id);
        if (!Double.isFinite(capacidad) || capacidad < 0)
            throw new IllegalArgumentException("Capacidad inválida en " + id + ": " + capacidad);
        if (!Double.isFinite(consumo) || consumo < 0)
            throw new IllegalArgumentException("Consumo inválido en " + id + ": " + consumo);
        if (!Double.isFinite(cargaInicial) || cargaInicial < 0)
            throw new IllegalArgumentException("Carga inicial inválida en " + id + ": " + cargaInicial);
        nombre = (nombre == null || nombre.isBlank()) ? id : nombre.trim();
    }

    public boolean esFuente() { return tipo == TipoNodo.FUENTE; }

    public boolean esDispositivo() { return tipo == TipoNodo.DISPOSITIVO; }

    @Override
    public String toString() { return id + " (" + tipo + ")"; }
}

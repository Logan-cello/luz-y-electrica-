package redes.ui;

/** Modos de lectura visual del mapa; todos usan resultados reales de los algoritmos. */
public enum ModoVista {
    GENERAL("General", "Topología y estado general"),
    SERVICIO("Servicio", "Cobertura y presión residual"),
    FALLAS("Fallas", "Componentes fuera de servicio"),
    FLUJO("Flujo", "Entrega de capacidad por dispositivo"),
    VULNERABILIDAD("Vulnerabilidad", "Puentes y puntos de articulación");

    private final String etiqueta;
    private final String descripcion;

    ModoVista(String etiqueta, String descripcion) {
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
    }

    public String etiqueta() { return etiqueta; }
    public String descripcion() { return descripcion; }
}

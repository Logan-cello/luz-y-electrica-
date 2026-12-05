package redes.ui;

/** Pestañas del centro de análisis. */
public enum PestanaAnalisis {
    SERVICIO("Servicio"),
    AFECTADOS("Afectados"),
    PLAN("Plan de reparación"),
    VULNERABILIDAD("Vulnerabilidad"),
    CAPACIDAD("Capacidad");

    private final String etiqueta;
    PestanaAnalisis(String etiqueta) { this.etiqueta = etiqueta; }
    public String etiqueta() { return etiqueta; }
}

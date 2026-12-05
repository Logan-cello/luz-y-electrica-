package redes.ui;

/** Elemento seleccionado actualmente en el mapa. */
public record Seleccion(Tipo tipo, String id) {
    public enum Tipo { NODO, ARISTA }

    public static final Seleccion VACIA = new Seleccion(null, null);

    public static Seleccion nodo(String id) { return new Seleccion(Tipo.NODO, id); }

    public static Seleccion arista(String id) { return new Seleccion(Tipo.ARISTA, id); }

    public boolean vacia() { return tipo == null || id == null; }

    public boolean esNodo(String nodoId) { return tipo == Tipo.NODO && id.equals(nodoId); }

    public boolean esArista(String aristaId) { return tipo == Tipo.ARISTA && id.equals(aristaId); }
}

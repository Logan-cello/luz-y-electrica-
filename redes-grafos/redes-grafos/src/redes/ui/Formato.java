package redes.ui;

import java.awt.FontMetrics;
import java.util.Locale;

/** Formato numérico y de texto común a la interfaz. */
public final class Formato {
    private Formato() { }

    public static String num(double v) {
        if (!Double.isFinite(v)) return "∞";
        if (Math.abs(v - Math.rint(v)) < 1e-9) return String.format(Locale.ROOT, "%.0f", v);
        return String.format(Locale.ROOT, "%.1f", v);
    }

    public static String num(double v, int decimales) {
        if (!Double.isFinite(v)) return "∞";
        return String.format(Locale.ROOT, "%." + decimales + "f", v);
    }

    public static String porcentaje(double fraccion) {
        return String.format(Locale.ROOT, "%.0f%%", fraccion * 100);
    }

    public static String capacidad(double c, String unidad) {
        return c <= 0 ? "Sin límite" : num(c) + " " + unidad;
    }

    public static String plural(long n, String singular, String plural) {
        return n + " " + (n == 1 ? singular : plural);
    }

    public static String recortar(String texto, FontMetrics fm, int max) {
        if (texto == null) return "";
        if (fm.stringWidth(texto) <= max) return texto;
        String puntos = "…";
        int fin = texto.length();
        while (fin > 0 && fm.stringWidth(texto.substring(0, fin) + puntos) > max) fin--;
        return texto.substring(0, Math.max(0, fin)) + puntos;
    }

    public static String titulo(String s) {
        if (s == null || s.isBlank()) return "";
        String bajo = s.toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(bajo.charAt(0)) + bajo.substring(1);
    }
}

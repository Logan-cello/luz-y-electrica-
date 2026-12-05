package redes.ui;

import redes.algoritmos.FlujoCapacidad;
import redes.algoritmos.PlanReparacion;
import redes.algoritmos.Servicio;
import redes.algoritmos.Vulnerabilidad;
import redes.modelo.Escenario;
import redes.modelo.Nodo;
import redes.modelo.Red;

import java.util.*;

/**
 * Fotografía coherente de todos los resultados existentes para una red y su escenario.
 * Solo orquesta los algoritmos del paquete {@code redes.algoritmos}; no reimplementa ninguno.
 */
public record AnalisisRed(
        Escenario escenario,
        Map<String, Double> presiones,
        Set<String> servidos,
        Set<String> servidosBase,
        Set<String> afectados,
        Map<String, FlujoCapacidad.Entrega> entregaPorDispositivo,
        List<PlanReparacion.Paso> plan,
        List<Vulnerabilidad.Hallazgo> vulnerabilidades,
        Map<String, Vulnerabilidad.Hallazgo> puentes,
        Map<String, Vulnerabilidad.Hallazgo> articulaciones,
        int totalDispositivos,
        double demandaTotal,
        double demandaAfectada,
        double demandaConectada,
        double entregadoTotal) {

    public static AnalisisRed calcular(Red red) {
        Escenario esc = red.escenario();
        Servicio.Resultado actual = Servicio.calcular(red, esc);
        Servicio.Resultado base = Servicio.calcular(red, Escenario.SIN_FALLAS);

        Set<String> afectados = new TreeSet<>(base.servidos());
        afectados.removeAll(actual.servidos());

        List<FlujoCapacidad.Entrega> entregas = FlujoCapacidad.simular(red, esc);
        Map<String, FlujoCapacidad.Entrega> porDispositivo = new LinkedHashMap<>();
        for (FlujoCapacidad.Entrega e : entregas) porDispositivo.put(e.dispositivo(), e);

        List<PlanReparacion.Paso> plan = esc.totalFallas() == 0
                ? List.of() : List.copyOf(PlanReparacion.calcular(red));

        List<Vulnerabilidad.Hallazgo> vulnerabilidades = List.copyOf(Vulnerabilidad.analizar(red));
        Map<String, Vulnerabilidad.Hallazgo> puentes = new LinkedHashMap<>();
        Map<String, Vulnerabilidad.Hallazgo> articulaciones = new LinkedHashMap<>();
        for (Vulnerabilidad.Hallazgo h : vulnerabilidades) {
            if (h.clase() == Vulnerabilidad.Clase.PUENTE) puentes.putIfAbsent(h.id(), h);
            else articulaciones.putIfAbsent(h.id(), h);
        }

        double demandaTotal = 0, demandaAfectada = 0, demandaConectada = 0, entregado = 0;
        for (Nodo d : red.dispositivos()) {
            demandaTotal += d.consumo();
            if (afectados.contains(d.id())) demandaAfectada += d.consumo();
            FlujoCapacidad.Entrega e = porDispositivo.get(d.id());
            if (e != null) {
                demandaConectada += e.demanda();
                entregado += e.entregado();
            }
        }
        return new AnalisisRed(esc, Map.copyOf(actual.presion()), Set.copyOf(actual.servidos()),
                Set.copyOf(base.servidos()), Collections.unmodifiableSet(afectados),
                Collections.unmodifiableMap(porDispositivo), plan, vulnerabilidades,
                Collections.unmodifiableMap(puentes), Collections.unmodifiableMap(articulaciones),
                red.dispositivos().size(), demandaTotal, demandaAfectada, demandaConectada, entregado);
    }

    public boolean servido(String id) { return servidos.contains(id); }

    public boolean alcanzado(String id) { return presiones.containsKey(id); }

    public double presion(String id) { return presiones.getOrDefault(id, Double.NaN); }

    public FlujoCapacidad.Entrega entrega(String id) { return entregaPorDispositivo.get(id); }

    public Vulnerabilidad.Hallazgo puente(String id) { return puentes.get(id); }

    public Vulnerabilidad.Hallazgo articulacion(String id) { return articulaciones.get(id); }

    public boolean esAfectado(String id) { return afectados.contains(id); }

    public double cobertura() {
        return totalDispositivos == 0 ? 0 : (double) servidos.size() / totalDispositivos;
    }

    public double coberturaDemanda() {
        return demandaTotal <= 0 ? 0 : entregadoTotal / demandaTotal;
    }

    public double deficitTotal() { return Math.max(0, demandaConectada - entregadoTotal); }

    public String motivoAfectacion(Red red, String id) {
        if (!red.escenario().nodoOperativo(id)) return "Dispositivo averiado";
        return "Sin conectividad o presión insuficiente";
    }
}

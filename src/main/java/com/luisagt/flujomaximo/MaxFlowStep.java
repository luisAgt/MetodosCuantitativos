/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luisagt.flujomaximo;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
/**
 *
 * @author pitbu
 */
public class MaxFlowStep {

    private final int iteracion;
    private final List<String> ruta;
    private final int flujoPosible;
    private final int flujoMaximo;
    private final boolean usaAristaInversa;

    private final Map<Edge, Integer> capacidadesResiduales;
    private final Map<Edge, Integer> capacidadesInversas;

    public MaxFlowStep(
            int iteracion,
            List<String> ruta,
            int flujoPosible,
            int flujoMaximo,
            boolean usaAristaInversa,
            Map<Edge, Integer> capacidadesResiduales,
            Map<Edge, Integer> capacidadesInversas) {

        this.iteracion = iteracion;
        this.ruta = List.copyOf(ruta);
        this.flujoPosible = flujoPosible;
        this.flujoMaximo = flujoMaximo;
        this.usaAristaInversa = usaAristaInversa;

        this.capacidadesResiduales = Collections.unmodifiableMap(
                new IdentityHashMap<>(capacidadesResiduales));

        this.capacidadesInversas = Collections.unmodifiableMap(
                new IdentityHashMap<>(capacidadesInversas));
    }

    public int getIteracion() {
        return iteracion;
    }

    public List<String> getRuta() {
        return ruta;
    }

    public String getRutaTexto() {
        return String.join(" → ", ruta);
    }

    public int getFlujoPosible() {
        return flujoPosible;
    }

    public int getFlujoMaximo() {
        return flujoMaximo;
    }

    public boolean usaAristaInversa() {
        return usaAristaInversa;
    }

    public Map<Edge, Integer> getCapacidadesResiduales() {
        return capacidadesResiduales;
    }

    public Map<Edge, Integer> getCapacidadesInversas() {
        return capacidadesInversas;
    }
}
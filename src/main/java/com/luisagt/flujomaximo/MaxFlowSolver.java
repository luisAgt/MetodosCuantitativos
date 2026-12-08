/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luisagt.flujomaximo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
/**
 *
 * @author pitbu
 */
public class MaxFlowSolver {

    private final Map<String, List<ResidualEdge>> adjacency =
            new LinkedHashMap<>();

    private final Map<Edge, ResidualEdge> aristasOriginales =
            new IdentityHashMap<>();

    private final List<Edge> edges;

    public MaxFlowSolver(List<String> nodes, List<Edge> edges) {

        this.edges = new ArrayList<>(edges);

        for (String node : nodes) {
            adjacency.put(node, new ArrayList<>());
        }

        for (Edge edge : edges) {

            if (!adjacency.containsKey(edge.getOrigen())
                    || !adjacency.containsKey(edge.getDestino())) {
                throw new IllegalArgumentException(
                        "La conexión contiene un nodo inexistente.");
            }

            if (edge.getCapacidad() <= 0) {
                throw new IllegalArgumentException(
                        "Las capacidades deben ser mayores que cero.");
            }

            ResidualEdge forward = new ResidualEdge(
                    edge.getOrigen(),
                    edge.getDestino(),
                    edge.getCapacidad(),
                    edge,
                    false
            );

            ResidualEdge reverse = new ResidualEdge(
                    edge.getDestino(),
                    edge.getOrigen(),
                    0,
                    edge,
                    true
            );

            forward.reverseEdge = reverse;
            reverse.reverseEdge = forward;

            adjacency.get(edge.getOrigen()).add(forward);
            adjacency.get(edge.getDestino()).add(reverse);

            aristasOriginales.put(edge, forward);
        }
    }

    public List<MaxFlowStep> solve(String source, String sink) {

        if (!adjacency.containsKey(source)
                || !adjacency.containsKey(sink)) {
            throw new IllegalArgumentException(
                    "La fuente o el destino no existen.");
        }

        if (source.equals(sink)) {
            throw new IllegalArgumentException(
                    "La fuente y el destino deben ser diferentes.");
        }

        List<MaxFlowStep> steps = new ArrayList<>();

        int flujoMaximo = 0;

        // Guardar el estado inicial de la red.
        steps.add(crearPaso(
                0,
                Collections.emptyList(),
                0,
                0,
                false
        ));

        while (true) {

            Map<String, ResidualEdge> parent = new HashMap<>();

            Queue<String> queue = new ArrayDeque<>();
            Set<String> visited = new HashSet<>();

            queue.add(source);
            visited.add(source);

            // Buscar una ruta mediante BFS.
            while (!queue.isEmpty() && !visited.contains(sink)) {

                String current = queue.poll();

                for (ResidualEdge edge : adjacency.get(current)) {

                    if (edge.residual > 0
                            && visited.add(edge.to)) {

                        parent.put(edge.to, edge);
                        queue.add(edge.to);
                    }
                }
            }

            // Si no existe ruta, terminamos.
            if (!visited.contains(sink)) {
                break;
            }

            // Encontrar el flujo posible (PF).
            int flujoPosible = Integer.MAX_VALUE;

            String current = sink;

            while (!current.equals(source)) {

                ResidualEdge edge = parent.get(current);

                flujoPosible = Math.min(
                        flujoPosible,
                        edge.residual
                );

                current = edge.from;
            }

            // Reconstruir la ruta encontrada.
            List<ResidualEdge> rutaAristas = new ArrayList<>();

            current = sink;

            while (!current.equals(source)) {

                ResidualEdge edge = parent.get(current);

                rutaAristas.add(edge);

                current = edge.from;
            }

            Collections.reverse(rutaAristas);

            List<String> ruta = new ArrayList<>();
            ruta.add(source);

            boolean usaAristaInversa = false;

            for (ResidualEdge edge : rutaAristas) {

                ruta.add(edge.to);

                if (edge.reverse) {
                    usaAristaInversa = true;
                }
            }

            // Actualizar las capacidades residuales.
            for (ResidualEdge edge : rutaAristas) {

                edge.residual -= flujoPosible;

                edge.reverseEdge.residual += flujoPosible;
            }

            // Actualizar el flujo máximo acumulado.
            flujoMaximo += flujoPosible;

            // Guardar el estado de esta iteración.
            steps.add(crearPaso(
                    steps.size(),
                    ruta,
                    flujoPosible,
                    flujoMaximo,
                    usaAristaInversa
            ));
        }

        return steps;
    }

    private MaxFlowStep crearPaso(
            int iteracion,
            List<String> ruta,
            int flujoPosible,
            int flujoMaximo,
            boolean usaAristaInversa) {

        Map<Edge, Integer> residuales = new IdentityHashMap<>();
        Map<Edge, Integer> inversas = new IdentityHashMap<>();

        for (Edge edge : edges) {

            ResidualEdge original = aristasOriginales.get(edge);

            residuales.put(edge, original.residual);

            inversas.put(
                    edge,
                    original.reverseEdge.residual
            );
        }

        return new MaxFlowStep(
                iteracion,
                ruta,
                flujoPosible,
                flujoMaximo,
                usaAristaInversa,
                residuales,
                inversas
        );
    }

    // Representación interna de las aristas residuales.
    private static class ResidualEdge {

        String from;
        String to;

        int residual;

        Edge original;
        boolean reverse;

        ResidualEdge reverseEdge;

        ResidualEdge(
                String from,
                String to,
                int residual,
                Edge original,
                boolean reverse) {

            this.from = from;
            this.to = to;
            this.residual = residual;
            this.original = original;
            this.reverse = reverse;
        }
    }
}
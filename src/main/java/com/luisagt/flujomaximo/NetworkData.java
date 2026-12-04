/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luisagt.flujomaximo;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author agt.luis
 */
class NetworkData {
    
     private static final List<String> nodes = new ArrayList<>();
    private static final List<Edge> edges = new ArrayList<>();

    private static String source;
    private static String sink;

    public static void setNodes(List<String> nombres) {
        nodes.clear();
        nodes.addAll(nombres);

        // Si se redefine la lista de nodos,
        // las conexiones anteriores dejan de ser válidas.
        edges.clear();
        source = null;
        sink = null;
    }

    public static List<String> getNodes() {
        return new ArrayList<>(nodes);
    }

    public static void addEdge(Edge edge) {
        edges.add(edge);
    }

    public static void removeEdge(Edge edge) {
        edges.remove(edge);
    }

    public static List<Edge> getEdges() {
        return new ArrayList<>(edges);
    }

    public static void setTerminals(String sourceNode, String sinkNode) {
        source = sourceNode;
        sink = sinkNode;
    }

    public static String getSource() {
        return source;
    }

    public static String getSink() {
        return sink;
    }

    public static void clear() {
        nodes.clear();
        edges.clear();
        source = null;
        sink = null;
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luisagt.flujomaximo;

/**
 *
 * @author agt.luis
 */
class Edge {
    private final String origen;
    private final String destino;
    private final int capacidad;

    public Edge(String origen, String destino, int capacidad) {
        this.origen = origen;
        this.destino = destino;
        this.capacidad = capacidad;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }

    public int getCapacidad() {
        return capacidad;
    }

    @Override
    public String toString() {
        return origen + " → " + destino
                + "    |    Capacidad: " + capacidad;
    }
}

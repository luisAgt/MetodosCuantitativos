/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.luisagt.flujomaximo;


import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;

/**
 * FXML Controller class
 *
 * @author agt.luis
 */
public class NetworkController implements Initializable {

    @FXML private Pane networkPane;
    @FXML private Label lblResumen;

    private static final double NODE_RADIUS = 25;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        List<String> nodes = NetworkData.getNodes();

        lblResumen.setText(
                "Fuente: " + NetworkData.getSource()
                + "    |    Destino: " + NetworkData.getSink()
                + "    |    Nodos: " + nodes.size()
                + "    |    Aristas: " + NetworkData.getEdges().size()
        );

        dibujarRed();
    }

    private void dibujarRed() {

        networkPane.getChildren().clear();

        List<String> nodes = NetworkData.getNodes();
        if (nodes.isEmpty()) {
            return;
        }

        double width = networkPane.getPrefWidth();
        double height = networkPane.getPrefHeight();

        double centerX = width / 2;
        double centerY = height / 2;
        double radius = Math.min(width, height) * 0.36;

        Map<String, Point2D> posiciones = new HashMap<>();

        for (int i = 0; i < nodes.size(); i++) {

            double angle = -Math.PI / 2
                    + 2 * Math.PI * i / nodes.size();

            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);

            posiciones.put(nodes.get(i), new Point2D(x, y));
        }

        // Dibujar primero las conexiones, para que queden detrás de los nodos.
        for (Edge edge : NetworkData.getEdges()) {

            Point2D inicio = posiciones.get(edge.getOrigen());
            Point2D fin = posiciones.get(edge.getDestino());

            if (inicio == null || fin == null) {
                continue;
            }

            dibujarArista(inicio, fin, edge);
        }

        // Dibujar los nodos encima de las conexiones.
        for (String nodo : nodes) {

            Point2D posicion = posiciones.get(nodo);

            Circle circulo = new Circle(
                    posicion.getX(),
                    posicion.getY(),
                    NODE_RADIUS
            );

            circulo.setFill(Color.LIGHTBLUE);
            circulo.setStroke(Color.DARKBLUE);
            circulo.setStrokeWidth(2);

            Text etiqueta = new Text(nodo);
            etiqueta.setX(posicion.getX() - etiqueta.getLayoutBounds().getWidth() / 2);
            etiqueta.setY(posicion.getY() + 5);

            networkPane.getChildren().addAll(circulo, etiqueta);
        }
    }

    private void dibujarArista(Point2D inicio, Point2D fin, Edge edge) {

        double dx = fin.getX() - inicio.getX();
        double dy = fin.getY() - inicio.getY();
        double distancia = Math.sqrt(dx * dx + dy * dy);

        if (distancia == 0) {
            return;
        }

        double ux = dx / distancia;
        double uy = dy / distancia;

        // Acortar la línea para que no atraviese los círculos.
        double x1 = inicio.getX() + ux * NODE_RADIUS;
        double y1 = inicio.getY() + uy * NODE_RADIUS;
        double x2 = fin.getX() - ux * NODE_RADIUS;
        double y2 = fin.getY() - uy * NODE_RADIUS;

        Line linea = new Line(x1, y1, x2, y2);
        linea.setStroke(Color.GRAY);
        linea.setStrokeWidth(2);

        // Punta de flecha.
        double arrowLength = 12;
        double arrowWidth = 7;

        double baseX = x2 - ux * arrowLength;
        double baseY = y2 - uy * arrowLength;

        double perpX = -uy;
        double perpY = ux;

        Polygon flecha = new Polygon(
                x2, y2,
                baseX + perpX * arrowWidth, baseY + perpY * arrowWidth,
                baseX - perpX * arrowWidth, baseY - perpY * arrowWidth
        );

        flecha.setFill(Color.GRAY);

        // Etiqueta de capacidad.
        Text etiqueta = new Text(String.valueOf(edge.getCapacidad()));
        etiqueta.setX((x1 + x2) / 2 + 5);
        etiqueta.setY((y1 + y2) / 2 - 5);
        etiqueta.setFill(Color.DARKRED);

        networkPane.getChildren().addAll(linea, flecha, etiqueta);
    }

    @FXML
    private void volver() throws IOException {
        App.setRoot("edges");
    }

    @FXML
    private void resolver() {        
        try {
            System.out.println("\n===== DATOS DE LA RED =====");

            System.out.println("Fuente: " + NetworkData.getSource());
            System.out.println("Destino: " + NetworkData.getSink());

            for (Edge edge : NetworkData.getEdges()) {
                System.out.println(
                    edge.getOrigen() + " -> "
                    + edge.getDestino() + " | "
                    + edge.getCapacidad()
                );
            }

            System.out.println("===========================\n");
            MaxFlowSolver solver = new MaxFlowSolver(
                    NetworkData.getNodes(),
                    NetworkData.getEdges()
            );

            List<MaxFlowStep> pasos = solver.solve(
                    NetworkData.getSource(),
                    NetworkData.getSink()
            );

            for (MaxFlowStep paso : pasos) {

                if (paso.getIteracion() == 0) {
                    continue;
                }

                System.out.println(
                        "Iteración: " + paso.getIteracion()
                        + " | Ruta: " + paso.getRutaTexto()
                        + " | PF: " + paso.getFlujoPosible()
                        + " | Flujo máximo: " + paso.getFlujoMaximo()
                );
            }

            MaxFlowStep resultado = pasos.get(pasos.size() - 1);

            lblResumen.setText(
                    "Flujo máximo encontrado: "
                    + resultado.getFlujoMaximo() + 
                    "\nLa red está lista. El siguiente paso será ejecutar el algitmo."
            );

        } catch (IllegalArgumentException e) {

            lblResumen.setText(e.getMessage());
        }
    }
}

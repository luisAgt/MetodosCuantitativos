
package com.luisagt.flujomaximo;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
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
    @FXML private Label lblEstado;
    @FXML private Label lblFlujoMaximo;

    @FXML private TableView<MaxFlowStep> tablaResolucion;
    @FXML private TableColumn<MaxFlowStep, String> colIteracion;
    @FXML private TableColumn<MaxFlowStep, String> colRuta;
    @FXML private TableColumn<MaxFlowStep, String> colPF;
    @FXML private TableColumn<MaxFlowStep, String> colFlujoMaximo;

    @FXML private Button btnPrimero;
    @FXML private Button btnAnterior;
    @FXML private Button btnSiguiente;
    @FXML private Button btnUltimo;

    private static final double NODE_RADIUS = 25;

    private List<MaxFlowStep> pasos = new ArrayList<>();

    // Índice del estado que se está visualizando.
    // El estado 0 representa la red original.
    private int pasoActual = 0;

    private boolean calculado = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        List<String> nodes = NetworkData.getNodes();

        lblResumen.setText(
                "Fuente: " + NetworkData.getSource()
                + "    |    Destino: " + NetworkData.getSink()
                + "    |    Nodos: " + nodes.size()
                + "    |    Aristas: " + NetworkData.getEdges().size()
        );

        configurarTabla();
        
        networkPane.widthProperty().addListener(
        (observable, anterior, nuevo) -> {

            if (nuevo.doubleValue() > 0) {

                if (calculado && !pasos.isEmpty()) {
                    dibujarRed(pasos.get(pasoActual));
                } else {
                    dibujarRed();
                }
            }
        }
);

        dibujarRed();

        actualizarControles();
    }

    // Configuración de las columnas de la tabla.
    private void configurarTabla() {

        colIteracion.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getIteracion())
                )
        );

        colRuta.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getRutaTexto()
                )
        );

        
        colPF.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        obtenerPF(data.getValue())
                )
        );


        colFlujoMaximo.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getFlujoMaximo())
                )
        );

        // Cuando se selecciona una fila, se muestra su estado.
        tablaResolucion.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {

                    if (seleccionado != null && calculado) {

                        pasoActual = seleccionado.getIteracion();

                        actualizarVisualizacion();
                    }
                });
    }
    
    
    private String obtenerPF(MaxFlowStep paso) {

        int pf = paso.getFlujoPosible();

        List<String> ruta = paso.getRuta();

        for (int i = 0; i < ruta.size() - 1; i++) {

            String origen = ruta.get(i);
            String destino = ruta.get(i + 1);

            for (Edge edge : NetworkData.getEdges()) {

                boolean directa =
                        edge.getOrigen().equals(origen)
                        && edge.getDestino().equals(destino);

                boolean inversa =
                        edge.getOrigen().equals(destino)
                        && edge.getDestino().equals(origen);

                if (directa) {

                    int residual = paso.getCapacidadesResiduales()
                            .getOrDefault(edge, 0);

                    if (residual == 0) {
                        return "(" + origen + "-" + destino + ") " + pf;
                    }
                }

                if (inversa) {

                    int residual = paso.getCapacidadesInversas()
                            .getOrDefault(edge, 0);

                    if (residual == 0) {
                        return "(" + origen + "-" + destino + ") " + pf;
                    }
                }
            }
        }

        return String.valueOf(pf);
    }

    // Ejecutar el algoritmo de flujo máximo.
    @FXML
    private void resolver() {

        try {

            MaxFlowSolver solver = new MaxFlowSolver(
                    NetworkData.getNodes(),
                    NetworkData.getEdges()
            );

            pasos = solver.solve(
                    NetworkData.getSource(),
                    NetworkData.getSink()
            );

            if (pasos.isEmpty()) {
                lblEstado.setText("No se encontraron resultados.");
                return;
            }

            calculado = true;

            // La tabla contiene únicamente las iteraciones reales.
            tablaResolucion.getItems().clear();

            for (MaxFlowStep paso : pasos) {

                if (paso.getIteracion() == 0) {
                    continue;
                }

                tablaResolucion.getItems().add(paso);
            }

            pasoActual = 0;

            actualizarVisualizacion();

            lblEstado.setText(
                    "Resolución completada. Utiliza los controles "
                    + "para recorrer las iteraciones."
            );

        } catch (IllegalArgumentException e) {

            lblEstado.setText(e.getMessage());
        }
    }

    // Actualiza el dibujo, la tabla y los indicadores.
    private void actualizarVisualizacion() {

        if (!calculado || pasos.isEmpty()) {
            return;
        }

        MaxFlowStep paso = pasos.get(pasoActual);

        dibujarRed(paso);

        lblFlujoMaximo.setText(
                "Flujo máximo: " + paso.getFlujoMaximo()
        );

        if (pasoActual == 0) {

            lblEstado.setText("Estado inicial de la red.");

            tablaResolucion.getSelectionModel().clearSelection();

        } else {

            String mensaje = "Iteración " + pasoActual
                    + " | Ruta: " + paso.getRutaTexto()
                    + " | PF: " + paso.getFlujoPosible();

            if (paso.usaAristaInversa()) {
                mensaje += " | Se utilizó una arista residual inversa.";
            }

            lblEstado.setText(mensaje);

            tablaResolucion.getSelectionModel()
                    .select(pasoActual - 1);

            tablaResolucion.scrollTo(pasoActual - 1);
        }

        actualizarControles();
    }

    // Navegación: primera iteración.
    @FXML
    private void irPrimero() {

        if (!calculado) return;

        pasoActual = 0;

        actualizarVisualizacion();
    }

    // Navegación: iteración anterior.
    @FXML
    private void irAnterior() {

        if (!calculado || pasoActual <= 0) return;

        pasoActual--;

        actualizarVisualizacion();
    }

    // Navegación: siguiente iteración.
    @FXML
    private void irSiguiente() {

        if (!calculado || pasoActual >= pasos.size() - 1) return;

        pasoActual++;

        actualizarVisualizacion();
    }

    // Navegación: última iteración.
    @FXML
    private void irUltimo() {

        if (!calculado) return;

        pasoActual = pasos.size() - 1;

        actualizarVisualizacion();
    }

    // Habilitar o deshabilitar los botones según el estado.
    private void actualizarControles() {

        boolean disponible = calculado && !pasos.isEmpty();

        btnPrimero.setDisable(!disponible || pasoActual == 0);
        btnAnterior.setDisable(!disponible || pasoActual == 0);

        btnSiguiente.setDisable(
                !disponible || pasoActual >= pasos.size() - 1
        );

        btnUltimo.setDisable(
                !disponible || pasoActual >= pasos.size() - 1
        );
    }

    // Dibujar la red utilizando el estado seleccionado.
    private void dibujarRed() {

        networkPane.getChildren().clear();

        List<String> nodes = NetworkData.getNodes();

        if (nodes.isEmpty()) {
            return;
        }

        double width = networkPane.getWidth();
        double height = networkPane.getHeight();

        // Valores de respaldo mientras JavaFX calcula el tamaño real.
        if (width <= 0) {
            width = networkPane.getPrefWidth();
        }

        if (height <= 0) {
            height = networkPane.getPrefHeight();
        }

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

        // Dibujar primero las conexiones.
        for (Edge edge : NetworkData.getEdges()) {

            Point2D inicio = posiciones.get(edge.getOrigen());
            Point2D fin = posiciones.get(edge.getDestino());

            if (inicio == null || fin == null) continue;

            dibujarArista(inicio, fin, edge, null);
        }

        // Dibujar los nodos encima de las conexiones.
        for (String nodo : nodes) {

            Point2D posicion = posiciones.get(nodo);

            Circle circulo = new Circle(
                    posicion.getX(),
                    posicion.getY(),
                    NODE_RADIUS
            );

            if (nodo.equals(NetworkData.getSource())) {

                circulo.setFill(Color.LIGHTGREEN);
                circulo.setStroke(Color.FORESTGREEN);

            } else if (nodo.equals(NetworkData.getSink())) {

                circulo.setFill(Color.LIGHTSALMON);
                circulo.setStroke(Color.DARKRED);

            } else {

                circulo.setFill(Color.LIGHTBLUE);
                circulo.setStroke(Color.DARKBLUE);
            }

            circulo.setStrokeWidth(2);

            Text etiqueta = new Text(nodo);

            etiqueta.setX(
                    posicion.getX()
                    - etiqueta.getLayoutBounds().getWidth() / 2
            );

            etiqueta.setY(posicion.getY() + 5);

            networkPane.getChildren().addAll(circulo, etiqueta);
        }
    }

    // Dibujar una arista con el estado de flujo correspondiente.
    private void dibujarArista(
            Point2D inicio,
            Point2D fin,
            Edge edge,
            MaxFlowStep paso) {

        double dx = fin.getX() - inicio.getX();
        double dy = fin.getY() - inicio.getY();

        double distancia = Math.sqrt(dx * dx + dy * dy);

        if (distancia == 0) return;

        double ux = dx / distancia;
        double uy = dy / distancia;

        // Acortar la línea para no atravesar los nodos.
        double x1 = inicio.getX() + ux * NODE_RADIUS;
        double y1 = inicio.getY() + uy * NODE_RADIUS;

        double x2 = fin.getX() - ux * NODE_RADIUS;
        double y2 = fin.getY() - uy * NODE_RADIUS;

        Color color = Color.GRAY;
        double grosor = 2;

        int flujoActual = 0;

        if (paso != null) {

            // El flujo enviado es la capacidad residual inversa.
            flujoActual = paso.getCapacidadesInversas()
                    .getOrDefault(edge, 0);

            List<String> ruta = paso.getRuta();

            // Comprobar si esta conexión pertenece a la ruta.
            for (int i = 0; i < ruta.size() - 1; i++) {

                String origenRuta = ruta.get(i);
                String destinoRuta = ruta.get(i + 1);

                boolean directa =
                        edge.getOrigen().equals(origenRuta)
                        && edge.getDestino().equals(destinoRuta);

                boolean inversa =
                        edge.getOrigen().equals(destinoRuta)
                        && edge.getDestino().equals(origenRuta);

                if (directa || inversa) {

                    color = inversa ? Color.ORANGE : Color.DODGERBLUE;
                    grosor = 4;

                    break;
                }
            }
        }

        Line linea = new Line(x1, y1, x2, y2);

        linea.setStroke(color);
        linea.setStrokeWidth(grosor);

        // Punta de flecha.
        double arrowLength = 12;
        double arrowWidth = 7;

        double baseX = x2 - ux * arrowLength;
        double baseY = y2 - uy * arrowLength;

        double perpX = -uy;
        double perpY = ux;

        Polygon flecha = new Polygon(
                x2, y2,
                baseX + perpX * arrowWidth,
                baseY + perpY * arrowWidth,
                baseX - perpX * arrowWidth,
                baseY - perpY * arrowWidth
        );

        flecha.setFill(color);

        // Mostrar capacidad original / flujo actual.
        String texto = edge.getCapacidad() + "/" + flujoActual;

        Text etiqueta = new Text(texto);

        etiqueta.setX((x1 + x2) / 2 + 5);
        etiqueta.setY((y1 + y2) / 2 - 8);

        etiqueta.setFill(color.darker());
        etiqueta.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        networkPane.getChildren().addAll(linea, flecha, etiqueta);
    }

    // Redibujar utilizando el paso seleccionado.
    private void dibujarRed(MaxFlowStep paso) {

        networkPane.getChildren().clear();

        List<String> nodes = NetworkData.getNodes();

        if (nodes.isEmpty()) return;

        double width = networkPane.getWidth();
        double height = networkPane.getHeight();

        // Valores de respaldo mientras JavaFX calcula el tamaño real.
        if (width <= 0) {
            width = networkPane.getPrefWidth();
        }

        if (height <= 0) {
            height = networkPane.getPrefHeight();
        }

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

        // Conexiones.
        for (Edge edge : NetworkData.getEdges()) {

            Point2D inicio = posiciones.get(edge.getOrigen());
            Point2D fin = posiciones.get(edge.getDestino());

            if (inicio == null || fin == null) continue;

            dibujarArista(inicio, fin, edge, paso);
        }

        // Nodos.
        for (String nodo : nodes) {

            Point2D posicion = posiciones.get(nodo);

            Circle circulo = new Circle(
                    posicion.getX(),
                    posicion.getY(),
                    NODE_RADIUS
            );

            if (nodo.equals(NetworkData.getSource())) {

                circulo.setFill(Color.LIGHTGREEN);
                circulo.setStroke(Color.FORESTGREEN);

            } else if (nodo.equals(NetworkData.getSink())) {

                circulo.setFill(Color.LIGHTSALMON);
                circulo.setStroke(Color.DARKRED);

            } else {

                circulo.setFill(Color.LIGHTBLUE);
                circulo.setStroke(Color.DARKBLUE);
            }

            circulo.setStrokeWidth(2);

            Text etiqueta = new Text(nodo);

            etiqueta.setX(
                    posicion.getX()
                    - etiqueta.getLayoutBounds().getWidth() / 2
            );

            etiqueta.setY(posicion.getY() + 5);

            networkPane.getChildren().addAll(circulo, etiqueta);
        }
    }

    @FXML
    private void volver() throws IOException {

        App.setRoot("edges");
    }
}

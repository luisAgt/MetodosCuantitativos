/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.luisagt.flujomaximo;


import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.TextFormatter;

/**
 * FXML Controller class
 *
 * @author agt.luis
 */
public class EdgesController implements Initializable {

    /**
     * Initializes the controller class.
     */
    
    @FXML private ComboBox<String> cmbOrigen;
    @FXML private ComboBox<String> cmbDestino;
    @FXML private TextField txtCapacidad;

    @FXML private ListView<Edge> listaAristas;

    @FXML private ComboBox<String> cmbFuente;
    @FXML private ComboBox<String> cmbSumidero;

    @FXML private Label lblNodosDisponibles;
    @FXML private Label lblMensaje;

    @FXML private Button btnContinuar;
    @FXML private Button btnEliminar;

    private final ObservableList<Edge> aristas =
            FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        List<String> nodos = NetworkData.getNodes();

        lblNodosDisponibles.setText(
                "Nodos disponibles: " + String.join(", ", nodos)
        );

        // Cargar los nodos en los selectores de conexiones.
        cmbOrigen.getItems().setAll(nodos);
        cmbDestino.getItems().setAll(nodos);

        // Cargar los nodos en los selectores de terminales.
        cmbFuente.getItems().setAll(nodos);
        cmbSumidero.getItems().setAll(nodos);

        // Selecciones iniciales.
        if (nodos.size() >= 2) {
            cmbOrigen.getSelectionModel().select(0);
            cmbDestino.getSelectionModel().select(1);

            cmbFuente.getSelectionModel().select(0);
            cmbSumidero.getSelectionModel().select(nodos.size() - 1);
        }

        // Permitir únicamente números enteros en capacidad.
        txtCapacidad.setTextFormatter(
                new TextFormatter<String>(change -> {
                    String nuevoTexto = change.getControlNewText();

                    if (nuevoTexto.matches("\\d*")) {
                        return change;
                    }

                    return null;
                })
        );

        // Configurar la lista.
        listaAristas.setItems(aristas);

        listaAristas.setCellFactory(param ->
                new ListCell<Edge>() {
                    @Override
                    protected void updateItem(Edge item, boolean empty) {
                        super.updateItem(item, empty);

                        if (empty || item == null) {
                            setText(null);
                        } else {
                            setText(item.toString());
                        }
                    }
                }
        );

        // Recuperar conexiones existentes.
        aristas.setAll(NetworkData.getEdges());

        btnContinuar.setDisable(aristas.isEmpty());

        if (nodos.size() < 2) {
            lblMensaje.setText(
                    "Se necesitan al menos dos nodos."
            );
            btnContinuar.setDisable(true);
            btnAgregar.setDisable(true);
        }
    }

    @FXML
    private Button btnAgregar;

    @FXML
    private void agregarArista() {

        String origen = cmbOrigen.getValue();
        String destino = cmbDestino.getValue();
        String textoCapacidad = txtCapacidad.getText().trim();

        if (origen == null || destino == null) {
            lblMensaje.setText(
                    "Selecciona el origen y el destino."
            );
            return;
        }

        if (origen.equalsIgnoreCase(destino)) {
            lblMensaje.setText(
                    "Un nodo no puede conectarse consigo mismo."
            );
            return;
        }

        if (textoCapacidad.isEmpty()) {
            lblMensaje.setText(
                    "Introduce la capacidad de la conexión."
            );
            return;
        }

        int capacidad;

        try {
            capacidad = Integer.parseInt(textoCapacidad);
        } catch (NumberFormatException e) {
            lblMensaje.setText(
                    "La capacidad introducida no es válida."
            );
            return;
        }

        if (capacidad <= 0) {
            lblMensaje.setText(
                    "La capacidad debe ser mayor que cero."
            );
            return;
        }

        // Comprobar que no exista ya la misma conexión.
        for (Edge edge : aristas) {

            boolean mismaConexion =
                    edge.getOrigen().equalsIgnoreCase(origen)
                    && edge.getDestino().equalsIgnoreCase(destino);

            if (mismaConexion) {
                lblMensaje.setText(
                        "Esta conexión ya se encuentra registrada."
                );
                return;
            }
        }

        Edge nuevaArista = new Edge(
                origen,
                destino,
                capacidad
        );

        aristas.add(nuevaArista);
        NetworkData.addEdge(nuevaArista);

        btnContinuar.setDisable(false);

        txtCapacidad.clear();

        lblMensaje.setText(
                "Conexión agregada correctamente."
        );
    }

    @FXML
    private void eliminarArista() {

        Edge seleccionada =
                listaAristas.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            lblMensaje.setText(
                    "Selecciona una conexión para eliminar."
            );
            return;
        }

        aristas.remove(seleccionada);
        NetworkData.removeEdge(seleccionada);

        btnContinuar.setDisable(aristas.isEmpty());

        lblMensaje.setText(
                "Conexión eliminada correctamente."
        );
    }

    @FXML
    private void continuar() throws IOException  {

        if (aristas.isEmpty()) {
            lblMensaje.setText(
                    "Debes agregar al menos una conexión."
            );
            return;
        }

        String fuente = cmbFuente.getValue();
        String sumidero = cmbSumidero.getValue();

        if (fuente == null || sumidero == null) {
            lblMensaje.setText(
                    "Selecciona el nodo fuente y el destino."
            );
            return;
        }

        if (fuente.equalsIgnoreCase(sumidero)) {
            lblMensaje.setText(
                    "La fuente y el destino deben ser diferentes."
            );
            return;
        }

        
        NetworkData.setTerminals(fuente, sumidero);
        App.setRoot("network");
//        NetworkData.setTerminals(fuente, sumidero);
//
//        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
//        alerta.setTitle("Red configurada");
//        alerta.setHeaderText("Configuración completada");
//        alerta.setContentText(
//                "Nodos: " + NetworkData.getNodes().size()
//                + "\nConexiones: " + aristas.size()
//                + "\nFuente: " + fuente
//                + "\nDestino: " + sumidero
//        );
//        alerta.showAndWait();
    }

    @FXML
    private void volver() throws IOException {
        NetworkData.setNodes(NetworkData.getNodes());
        App.setRoot("problem");
    }
    
}

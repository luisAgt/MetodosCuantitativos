/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.luisagt.flujomaximo;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author agt.luis
 */
public class ProblemController implements Initializable {

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        btnContinuar.setDisable(true);

        List<String> anteriores = NetworkData.getNodes();

        if (!anteriores.isEmpty()) {

            txtCantidadNodos.setText(
                    String.valueOf(anteriores.size())
            );

            generarNodos();

            for (int i = 0; i < anteriores.size(); i++) {
                camposNodos.get(i).setText(anteriores.get(i));
            }
        }
    }
    
    @FXML
    private TextField txtCantidadNodos;

    @FXML
    private VBox contenedorNodos;

    @FXML
    private Label lblMensaje;

    @FXML
    private Button btnContinuar;

    private final List<TextField> camposNodos = new ArrayList<>();

    @FXML
    private void generarNodos() {

        contenedorNodos.getChildren().clear();
        camposNodos.clear();
        btnContinuar.setDisable(true);

        int cantidad;

        try {
            cantidad = Integer.parseInt(
                txtCantidadNodos.getText().trim()
            );
        } catch (NumberFormatException e) {
            lblMensaje.setText(
                "Introduce una cantidad numérica válida."
            );
            return;
        }

        if (cantidad < 2 || cantidad > 20) {
            lblMensaje.setText(
                "La cantidad de nodos debe estar entre 2 y 20."
            );
            return;
        }

        for (int i = 1; i <= cantidad; i++) {

            Label etiqueta = new Label("Nodo " + i + ":");

            TextField campo = new TextField("N" + i);
            campo.setPromptText("Nombre del nodo");
            campo.setPrefWidth(200);

            HBox fila = new HBox(18);
            fila.setAlignment(Pos.CENTER);
            fila.getStyleClass().add("node-row");

            etiqueta.getStyleClass().add("field-label");

            campo.setPrefWidth(260);
            campo.setMaxWidth(260);

            fila.getChildren().addAll(etiqueta, campo);

            contenedorNodos.getChildren().add(fila);
            camposNodos.add(campo);
        }

        lblMensaje.setText(
            cantidad + " nodos generados correctamente.\n Asigne nombre a sus nodos."
        );

        btnContinuar.setDisable(false);
    }

    @FXML
    private void continuar() throws IOException {

        if (camposNodos.isEmpty()) {
            lblMensaje.setText(
                    "Primero debes generar los nodos."
            );
            return;
        }

        List<String> nombres = new ArrayList<>();
        Set<String> nombresUnicos = new HashSet<>();

        for (TextField campo : camposNodos) {

            String nombre = campo.getText().trim();

            if (nombre.isEmpty()) {
                lblMensaje.setText(
                        "Todos los nodos deben tener un nombre."
                );
                return;
            }

            if (!nombresUnicos.add(nombre.toLowerCase(Locale.ROOT))) {
                lblMensaje.setText(
                        "No puede haber nombres repetidos."
                );
                return;
            }

            nombres.add(nombre);
        }

        NetworkData.setNodes(nombres);

        App.setRoot("edges");
    }

    @FXML
    private void volver() throws IOException {
        NetworkData.clear();
        App.setRoot("primary");
    }
}

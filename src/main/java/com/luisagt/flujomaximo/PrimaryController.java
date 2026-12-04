package com.luisagt.flujomaximo;

import java.io.IOException;
import javafx.fxml.FXML;

public class PrimaryController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("secondary");
    }
    
    @FXML
    private void switchToProblem() throws IOException {
        App.setRoot("problem");
    }
}

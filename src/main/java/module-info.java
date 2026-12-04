module com.luisagt.flujomaximo {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.luisagt.flujomaximo to javafx.fxml;
    exports com.luisagt.flujomaximo;
}

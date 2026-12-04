module com.luisagt.flujomaximo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;

    opens com.luisagt.flujomaximo to javafx.fxml;
    exports com.luisagt.flujomaximo;
}

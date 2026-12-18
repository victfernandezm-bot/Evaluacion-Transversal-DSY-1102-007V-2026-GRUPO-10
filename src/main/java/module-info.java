module gestionisp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires com.google.gson;
    requires static lombok;

    opens gestionisp to javafx.fxml;
    opens gestionisp.app.controller to javafx.fxml;
    opens gestionisp.app.dao.entity to com.google.gson;
    exports gestionisp;
}

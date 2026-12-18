module gestionisp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires static lombok;

    opens gestionisp to javafx.fxml;
    opens gestionisp.app.controller to javafx.fxml;
    opens gestionisp.app.dao.entity to javafx.base;

    exports gestionisp;
    exports gestionisp.app.controller;
}

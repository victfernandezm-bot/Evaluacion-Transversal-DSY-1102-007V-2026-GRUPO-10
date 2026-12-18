package gestionisp.app.controller;

import gestionisp.app.dao.entity.Cliente;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClienteFormController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDireccion;

    private Cliente clienteResultado;

    @FXML
    private void onGuardar() {
        String rut = txtRut.getText() == null ? "" : txtRut.getText().trim();
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        String telefono = txtTelefono.getText() == null ? "" : txtTelefono.getText().trim();
        String direccion = txtDireccion.getText() == null ? "" : txtDireccion.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "RUT y Nombre son obligatorios.").showAndWait();
            return;
        }

        Cliente cliente = new Cliente();
        cliente.setRut(rut);
        cliente.setNombre(nombre);
        cliente.setTelefono(telefono);
        cliente.setDireccion(direccion);
        this.clienteResultado = cliente;

        cerrarVentana();
    }

    @FXML
    private void onCancelar() {
        this.clienteResultado = null;
        cerrarVentana();
    }

    public Cliente getClienteResultado() {
        return clienteResultado;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
        stage.close();
    }
}
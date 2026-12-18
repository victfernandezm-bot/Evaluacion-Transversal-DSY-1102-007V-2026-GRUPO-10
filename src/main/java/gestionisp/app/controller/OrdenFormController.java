package gestionisp.app.controller;

import gestionisp.app.dao.entity.CambioEquipo;
import gestionisp.app.dao.entity.InstalacionFibra;
import gestionisp.app.dao.entity.OrdenServicio;
import gestionisp.app.dao.entity.SoporteTecnico;
import gestionisp.app.dao.excepcion.ValidacionException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class OrdenFormController {

    @FXML private Label lblTituloForm;
    @FXML private ComboBox<String> cmbTipoOrden;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtClienteId;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtCostoBase;

    @FXML private VBox boxFibra;
    @FXML private TextField txtMetrosCable;
    @FXML private TextField txtEquipoOnt;
    @FXML private CheckBox chkFactibilidad;

    @FXML private VBox boxSoporte;
    @FXML private TextField txtDiagnostico;
    @FXML private ComboBox<String> cmbPrioridad;
    @FXML private CheckBox chkVisita;

    @FXML private VBox boxCambio;
    @FXML private TextField txtEquipoActual;
    @FXML private TextField txtEquipoNuevo;
    @FXML private TextField txtMotivo;

    private OrdenServicio ordenResultado;
    private boolean editando = false;

    @FXML
    public void initialize() {
        cmbTipoOrden.setItems(FXCollections.observableArrayList(
                "INSTALACION_FIBRA", "SOPORTE_TECNICO", "CAMBIO_EQUIPO"
        ));
        cmbEstado.setItems(FXCollections.observableArrayList(
                "PENDIENTE", "EN_PROCESO", "COMPLETADA", "CANCELADA"
        ));
        cmbPrioridad.setItems(FXCollections.observableArrayList("BAJA", "MEDIA", "ALTA"));

        cmbTipoOrden.valueProperty().addListener((obs, oldV, newV) -> alternarCamposTipo(newV));

        cmbTipoOrden.setValue("INSTALACION_FIBRA");
        cmbEstado.setValue("PENDIENTE");
        cmbPrioridad.setValue("MEDIA");
        cmbEstado.setDisable(true);
    }

    public void setOrdenParaEditar(OrdenServicio orden) {
        if (orden == null) {
            return;
        }
        editando = true;
        lblTituloForm.setText("Editar Orden de Servicio");
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        cmbEstado.setDisable(false);
        txtClienteId.setText(String.valueOf(orden.getClienteId()));
        cmbEstado.setValue(orden.getEstado());
        txtCostoBase.setText(String.valueOf(orden.getCostoBase()));

        if (orden instanceof InstalacionFibra f) {
            cmbTipoOrden.setValue("INSTALACION_FIBRA");
            cmbTipoOrden.setDisable(true);
            txtMetrosCable.setText(String.valueOf(f.getMetrosCable()));
            txtEquipoOnt.setText(f.getEquipoOnt());
            chkFactibilidad.setSelected(f.isFactibilidadOk());
        } else if (orden instanceof SoporteTecnico s) {
            cmbTipoOrden.setValue("SOPORTE_TECNICO");
            cmbTipoOrden.setDisable(true);
            txtDiagnostico.setText(s.getDiagnostico());
            cmbPrioridad.setValue(s.getPrioridad());
            chkVisita.setSelected(s.isVisitaDomicilio());
        } else if (orden instanceof CambioEquipo c) {
            cmbTipoOrden.setValue("CAMBIO_EQUIPO");
            cmbTipoOrden.setDisable(true);
            txtEquipoActual.setText(c.getEquipoActual());
            txtEquipoNuevo.setText(c.getEquipoNuevo());
            txtMotivo.setText(c.getMotivo());
        }
    }

    public OrdenServicio getOrdenResultado() {
        return ordenResultado;
    }

    private void alternarCamposTipo(String tipo) {
        boolean esFibra = "INSTALACION_FIBRA".equals(tipo);
        boolean esSoporte = "SOPORTE_TECNICO".equals(tipo);
        boolean esCambio = "CAMBIO_EQUIPO".equals(tipo);

        boxFibra.setDisable(!esFibra);
        boxSoporte.setDisable(!esSoporte);
        boxCambio.setDisable(!esCambio);
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
            if (!codigo.matches("ORD-[0-9]{4,}")) {
                throw new ValidacionException("El código debe tener formato ORD-1001.");
            }
            int clienteId = parseEntero(txtClienteId.getText(), "Cliente ID inválido.");
            double costoBase = parseDouble(txtCostoBase.getText(), "Costo base inválido.");
            if (costoBase < 0) {
                throw new ValidacionException("El costo base no puede ser negativo.");
            }

            String tipo = cmbTipoOrden.getValue();
            OrdenServicio orden;

            if ("INSTALACION_FIBRA".equals(tipo)) {
                InstalacionFibra f = new InstalacionFibra();
                f.setMetrosCable(parseEntero(txtMetrosCable.getText(), "Metros de cable inválidos."));
                f.setEquipoOnt(txtEquipoOnt.getText() == null ? "" : txtEquipoOnt.getText().trim());
                f.setFactibilidadOk(chkFactibilidad.isSelected());
                orden = f;
            } else if ("SOPORTE_TECNICO".equals(tipo)) {
                SoporteTecnico s = new SoporteTecnico();
                s.setDiagnostico(txtDiagnostico.getText() == null ? "" : txtDiagnostico.getText().trim());
                s.setPrioridad(cmbPrioridad.getValue());
                s.setVisitaDomicilio(chkVisita.isSelected());
                orden = s;
            } else {
                CambioEquipo c = new CambioEquipo();
                c.setEquipoActual(txtEquipoActual.getText() == null ? "" : txtEquipoActual.getText().trim());
                c.setEquipoNuevo(txtEquipoNuevo.getText() == null ? "" : txtEquipoNuevo.getText().trim());
                c.setMotivo(txtMotivo.getText() == null ? "" : txtMotivo.getText().trim());
                orden = c;
            }

            orden.setCodigo(codigo);
            orden.setClienteId(clienteId);
            orden.setEstado(editando ? cmbEstado.getValue() : "PENDIENTE");
            orden.setCostoBase(costoBase);

            ordenResultado = orden;
            cerrarVentana();
        } catch (ValidacionException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING, e.getMessage());
            alert.setHeaderText("Revisa el formulario");
            alert.showAndWait();
        }
    }

    @FXML
    private void onCancelar() {
        ordenResultado = null;
        cerrarVentana();
    }

    private int parseEntero(String valor, String mensajeError) throws ValidacionException {
        try {
            return Integer.parseInt(valor.trim());
        } catch (Exception e) {
            throw new ValidacionException(mensajeError);
        }
    }

    private double parseDouble(String valor, String mensajeError) throws ValidacionException {
        try {
            return Double.parseDouble(valor.trim());
        } catch (Exception e) {
            throw new ValidacionException(mensajeError);
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}

package gestionisp.app.controller;

import gestionisp.app.dao.ClienteDAOImpl;
import gestionisp.app.dao.OrdenServicioDAOImpl;
import gestionisp.app.dao.entity.Cliente;
import gestionisp.app.dao.entity.OrdenServicio;
import gestionisp.app.dao.excepcion.ValidacionException;
import gestionisp.app.repository.ClienteRepository;
import gestionisp.app.repository.OrdenServicioRepository;
import gestionisp.app.service.OrdenServicioService;
import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import gestionisp.app.dao.ClienteDAOImpl;
import gestionisp.app.dao.entity.Cliente;
import gestionisp.app.repository.ClienteRepository;

public class HomeController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private Label lblTotalOrdenes;
    @FXML private Label lblSumaCostos;
    @FXML private Label lblEstadoBar;
    @FXML private TableView<OrdenServicio> tablaOrdenes;
    @FXML private TableColumn<OrdenServicio, String> colCodigo;
    @FXML private TableColumn<OrdenServicio, String> colTipo;
    @FXML private TableColumn<OrdenServicio, Integer> colCliente;
    @FXML private TableColumn<OrdenServicio, String> colEstado;
    @FXML private TableColumn<OrdenServicio, String> colCosto;

    private final OrdenServicioRepository repository =
            new OrdenServicioRepository(new OrdenServicioDAOImpl());
    private final OrdenServicioService service =
            new OrdenServicioService(repository);
    private final ObservableList<OrdenServicio> masterData = FXCollections.observableArrayList();
    private final ClienteRepository clienteRepository =
        new ClienteRepository(new ClienteDAOImpl());
    private FilteredList<OrdenServicio> filteredData;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoNombre()));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("clienteId"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCosto.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("$%.0f", cell.getValue().calcularCostoTotal())));

        configurarEstilosFilaPorEstado();

        cmbTipo.setItems(FXCollections.observableArrayList(
                "TODOS", "INSTALACION_FIBRA", "SOPORTE_TECNICO", "CAMBIO_EQUIPO"
        ));
        cmbTipo.setValue("TODOS");

        filteredData = new FilteredList<>(masterData, o -> true);
        tablaOrdenes.setItems(filteredData);

        txtBuscar.textProperty().addListener((obs, oldV, newV) -> aplicarFiltros());
        cmbTipo.valueProperty().addListener((obs, oldV, newV) -> aplicarFiltros());

        cargarOrdenes();
    }

    private void configurarEstilosFilaPorEstado() {
        tablaOrdenes.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenServicio item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll(
                        "status-pendiente", "status-en-proceso", "status-completada", "status-cancelada"
                );
                if (item == null || empty || item.getEstado() == null) {
                    return;
                }
                switch (item.getEstado().toUpperCase()) {
                    case "PENDIENTE" -> getStyleClass().add("status-pendiente");
                    case "EN_PROCESO" -> getStyleClass().add("status-en-proceso");
                    case "COMPLETADA" -> getStyleClass().add("status-completada");
                    case "CANCELADA" -> getStyleClass().add("status-cancelada");
                    default -> { }
                }
            }
        });
    }
    @FXML
private void onNuevoCliente() {
    try {
        var url = getClass().getResource("/views/cliente_form.fxml");
        if (url == null) {
            mostrarError("No se encontró /views/cliente_form.fxml");
            return;
        }
        var loader = new javafx.fxml.FXMLLoader(url);
        var dialog = new javafx.stage.Stage();
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dialog.setTitle("Nuevo Cliente");
        dialog.setScene(new javafx.scene.Scene(loader.load()));
        dialog.showAndWait();

        ClienteFormController ctrl = loader.getController();
        Cliente nuevo = ctrl.getClienteResultado();
        if (nuevo != null) {
            clienteRepository.guardar(nuevo);
            lblEstadoBar.setText("Cliente guardado: " + nuevo.getRut());
            Alert ok = new Alert(Alert.AlertType.INFORMATION,
                    "Cliente registrado con RUT " + nuevo.getRut() + ".");
            ok.setHeaderText("Cliente guardado");
            ok.showAndWait();
}
    } catch (Exception e) {
        mostrarError("No se pudo guardar el cliente: " + e.getMessage());
    }
    }
    @FXML
    private void onNuevaOrden() {
        abrirFormulario(null).ifPresent(nueva -> {
            try {
                service.registrarOrden(nueva);
                cargarOrdenes();
                lblEstadoBar.setText("Orden creada: " + nueva.getCodigo());
            } catch (ValidacionException e) {
                mostrarAdvertencia(e.getMessage());
            } catch (SQLException e) {
                mostrarError("No se pudo guardar la orden en Oracle: " + e.getMessage());
            }
        });
    }

    @FXML
    private void onEditarOrden() {
        OrdenServicio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Selecciona una orden para editar.");
            return;
        }
        abrirFormulario(seleccionada).ifPresent(editada -> {
            try {
                service.actualizarOrden(editada);
                cargarOrdenes();
                lblEstadoBar.setText("Orden actualizada: " + editada.getCodigo());
            } catch (ValidacionException e) {
                mostrarAdvertencia(e.getMessage());
            } catch (SQLException e) {
                mostrarError("No se pudo actualizar la orden en Oracle: " + e.getMessage());
            }
        });
    }

    @FXML
    private void onEliminarOrden() {
        OrdenServicio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Selecciona una orden para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la orden " + seleccionada.getCodigo() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirmar eliminación");
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                service.eliminarOrden(seleccionada.getCodigo());
                cargarOrdenes();
                lblEstadoBar.setText("Orden eliminada: " + seleccionada.getCodigo());
            } catch (ValidacionException e) {
                mostrarAdvertencia(e.getMessage());
            } catch (SQLException e) {
                mostrarError("No se pudo eliminar la orden en Oracle: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onRefrescar() {
        cargarOrdenes();
    }

    private Optional<OrdenServicio> abrirFormulario(OrdenServicio ordenExistente) {
        try {
            URL fxmlUrl = getClass().getResource("/views/orden_form.fxml");
            if (fxmlUrl == null) {
                mostrarError("No se encontró el recurso /views/orden_form.fxml.");
                return Optional.empty();
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(ordenExistente == null ? "Nueva Orden" : "Editar Orden");

            Scene scene = new Scene(loader.load());
            URL cssUrl = getClass().getResource("/styles/app.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            dialog.setScene(scene);

            OrdenFormController controller = loader.getController();
            if (ordenExistente != null) {
                controller.setOrdenParaEditar(ordenExistente);
            }

            dialog.showAndWait();
            return Optional.ofNullable(controller.getOrdenResultado());
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
            return Optional.empty();
        }
    }

    private void cargarOrdenes() {
        try {
            masterData.setAll(service.listarTodas());
            actualizarIndicadores();
            lblEstadoBar.setText("Órdenes cargadas: " + masterData.size());
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar las órdenes desde Oracle: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String filtroTexto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbTipo.getValue();

        filteredData.setPredicate(orden -> {
            boolean coincideTipo = tipoSeleccionado == null
                    || "TODOS".equals(tipoSeleccionado)
                    || tipoSeleccionado.equalsIgnoreCase(orden.getTipoNombre());
            boolean coincideTexto = filtroTexto.isEmpty()
                    || (orden.getCodigo() != null && orden.getCodigo().toLowerCase().contains(filtroTexto))
                    || String.valueOf(orden.getClienteId()).contains(filtroTexto);
            return coincideTipo && coincideTexto;
        });
        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        lblTotalOrdenes.setText(String.valueOf(filteredData.size()));
        double suma = filteredData.stream().mapToDouble(OrdenServicio::calcularCostoTotal).sum();
        lblSumaCostos.setText(String.format("$%.0f", suma));
    }

    private void mostrarAdvertencia(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING, mensaje);
        alert.setHeaderText("Revisa la operación");
        alert.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR, mensaje);
        alert.setHeaderText("Error de operación");
        alert.showAndWait();
    }
}
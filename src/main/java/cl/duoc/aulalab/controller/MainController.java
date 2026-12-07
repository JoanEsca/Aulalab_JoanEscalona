package cl.duoc.aulalab.controller;

import cl.duoc.aulalab.dao.ReservaRepository;
import cl.duoc.aulalab.dao.ReservaTallerMYSQLDAO;
import cl.duoc.aulalab.madel.ReservaTaller;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TableView<ReservaTaller> tblReservas;
    @FXML private TableColumn<ReservaTaller, String> colCodigo;
    @FXML private TableColumn<ReservaTaller, String> colTipo;
    @FXML private TableColumn<ReservaTaller, String> colInstitucion;
    @FXML private TableColumn<ReservaTaller, String> colEstado;
    @FXML private TableColumn<ReservaTaller, String> colValor;

    private final ReservaRepository repository = new ReservaRepository(new ReservaTallerMYSQLDAO());
    private final ObservableList<ReservaTaller> listaReservas = FXCollections.observableArrayList();
    private FilteredList<ReservaTaller> listaFiltrada;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colInstitucion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getInstitucion().getNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colValor.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("$%,d", d.getValue().calcularValor())
        ));

        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "TallerQuimica", "TallerRobotica"));
        cbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaReservas, p -> true);
        tblReservas.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> filtrarTabla());
        cbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> filtrarTabla());

        cargarTabla();
    }

    private void filtrarTabla() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cbFiltroTipo.getValue();

        listaFiltrada.setPredicate(r -> {
            boolean coincideTipo = "Todos".equals(tipoSeleccionado) || r.getTipo().equals(tipoSeleccionado);
            boolean coincideTexto = texto.isEmpty()
                    || r.getCodigo().toLowerCase().contains(texto)
                    || r.getInstitucion().getNombre().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });
    }

    public void cargarTabla() {
        try {
            listaReservas.setAll(repository.obtenerTodas());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        ReservaTaller seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una solicitud de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    private void abrirFormulario(ReservaTaller reservaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/aulalab/view/formulario-view.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, reservaAEditar);

            Scene scene = new Scene(root);
            URL css = getClass().getResource("/cl/duoc/aulalab/view/estilos.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            Stage stage = new Stage();
            stage.setTitle(reservaAEditar == null ? "Nueva Solicitud de Taller" : "Editar Solicitud " + reservaAEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            cargarTabla();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir ventana", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        ReservaTaller seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una solicitud para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Está seguro de eliminar la solicitud " + seleccionada.getCodigo() + "?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminar(seleccionada.getCodigo());
                cargarTabla();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
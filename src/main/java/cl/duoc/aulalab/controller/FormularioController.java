package cl.duoc.aulalab.controller;

import cl.duoc.aulalab.dao.ReservaRepository;
import cl.duoc.aulalab.madel.Institucion;
import cl.duoc.aulalab.madel.ReservaTaller;
import cl.duoc.aulalab.madel.TallerQuimica;
import cl.duoc.aulalab.madel.TallerRobotica;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularioController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cbEstado;

    @FXML private CheckBox chkNuevaInstitucion;
    @FXML private ComboBox<Institucion> cbInstitucion;
    @FXML private TextField txtInstCodigo;
    @FXML private TextField txtInstNombre;
    @FXML private TextField txtInstCorreo;

    @FXML private TextField txtParticipantes;
    @FXML private ComboBox<String> cbNivel;
    @FXML private ComboBox<String> cbKit;
    @FXML private ComboBox<String> cbModalidad;

    private ReservaRepository repository;
    private ReservaTaller reservaEditando;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(TallerQuimica.TIPO, TallerRobotica.TIPO));
        cbEstado.setItems(FXCollections.observableArrayList(
                ReservaTaller.ESTADO_PENDIENTE,
                ReservaTaller.ESTADO_EN_PROCESO,
                ReservaTaller.ESTADO_FINALIZADA
        ));
        cbNivel.setItems(FXCollections.observableArrayList("inicial", "avanzado"));
        cbKit.setItems(FXCollections.observableArrayList("básico", "completo"));
        cbModalidad.setItems(FXCollections.observableArrayList("guiada", "autónoma"));

        // RF6: habilitar únicamente los campos del tipo seleccionado
        cbTipo.valueProperty().addListener((obs, viejo, nuevo) -> actualizarCamposPorTipo(nuevo));

        // RF1: alternar entre seleccionar institución existente o registrar nueva
        chkNuevaInstitucion.selectedProperty().addListener((obs, viejo, esNueva) -> actualizarCamposInstitucion(esNueva));

        cbTipo.setValue(TallerQuimica.TIPO);
        actualizarCamposInstitucion(false);
    }

    public void inicializarDatos(ReservaRepository repository, ReservaTaller reservaAEditar) {
        this.repository = repository;
        this.reservaEditando = reservaAEditar;

        try {
            cbInstitucion.setItems(FXCollections.observableArrayList(repository.obtenerInstituciones()));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudieron cargar las instituciones: " + e.getMessage());
        }

        if (reservaAEditar == null) {
            // Modo Registro (C6: inicia en Pendiente)
            cbEstado.setValue(ReservaTaller.ESTADO_PENDIENTE);
            cbEstado.setDisable(true);
        } else {
            // Modo Edición (RF4: código bloqueado y datos precargados)
            txtCodigo.setText(reservaAEditar.getCodigo());
            txtCodigo.setDisable(true);
            txtDescripcion.setText(reservaAEditar.getDescripcion());
            txtSesiones.setText(String.valueOf(reservaAEditar.getCantidadSesiones()));
            cbEstado.setValue(reservaAEditar.getEstado());
            cbEstado.setDisable(false);

            for (Institucion inst : cbInstitucion.getItems()) {
                if (inst.getCodigo().equals(reservaAEditar.getInstitucion().getCodigo())) {
                    cbInstitucion.setValue(inst);
                    break;
                }
            }

            if (reservaAEditar instanceof TallerQuimica q) {
                cbTipo.setValue(TallerQuimica.TIPO);
                txtParticipantes.setText(String.valueOf(q.getParticipantes()));
                cbNivel.setValue(q.getNivel());
            } else if (reservaAEditar instanceof TallerRobotica r) {
                cbTipo.setValue(TallerRobotica.TIPO);
                cbKit.setValue(r.getKit());
                cbModalidad.setValue(r.getModalidad());
            }
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esQuimica = TallerQuimica.TIPO.equals(tipo);

        txtParticipantes.setDisable(!esQuimica);
        cbNivel.setDisable(!esQuimica);

        cbKit.setDisable(esQuimica);
        cbModalidad.setDisable(esQuimica);
    }

    private void actualizarCamposInstitucion(boolean esNueva) {
        cbInstitucion.setDisable(esNueva);
        txtInstCodigo.setDisable(!esNueva);
        txtInstNombre.setDisable(!esNueva);
        txtInstCorreo.setDisable(!esNueva);
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            int sesiones = Integer.parseInt(txtSesiones.getText().trim());
            String estado = cbEstado.getValue();

            // Obtener o registrar la Institución (RF1)
            Institucion institucion;
            if (chkNuevaInstitucion.isSelected()) {
                institucion = new Institucion(
                        txtInstCodigo.getText().trim(),
                        txtInstNombre.getText().trim(),
                        txtInstCorreo.getText().trim()
                );
                repository.insertarInstitucion(institucion);
                cbInstitucion.getItems().add(institucion);
                cbInstitucion.setValue(institucion);
                chkNuevaInstitucion.setSelected(false);
            } else {
                institucion = cbInstitucion.getValue();
            }

            // Construir subtipo leyendo SOLO los campos habilitados (RF6)
            ReservaTaller reserva;
            if (TallerQuimica.TIPO.equals(cbTipo.getValue())) {
                int participantes = Integer.parseInt(txtParticipantes.getText().trim());
                String nivel = cbNivel.getValue();
                reserva = new TallerQuimica(codigo, descripcion, sesiones, institucion, participantes, nivel);
            } else {
                String kit = cbKit.getValue();
                String modalidad = cbModalidad.getValue();
                reserva = new TallerRobotica(codigo, descripcion, sesiones, institucion, kit, modalidad);
            }
            reserva.setEstado(estado);

            if (reservaEditando == null) {
                repository.insertar(reserva);
            } else {
                repository.actualizar(reserva);
            }

            cerrarVentana();

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato numérico inválido", "Sesiones y participantes deben ser números enteros.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

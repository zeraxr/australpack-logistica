package cl.duoc.australpack.controller;

import cl.duoc.australpack.exception.PersistenciaException;
import cl.duoc.australpack.exception.ValidacionEnvioException;
import cl.duoc.australpack.model.Envio;
import cl.duoc.australpack.repository.EnvioRepository;
import cl.duoc.australpack.repository.RemitenteRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String RUTA_FORMULARIO_FXML = "/cl/duoc/australpack/view/envio-form-view.fxml";
    private static final String RUTA_CSS = "/cl/duoc/australpack/css/styles.css";
    private static final String TEXTO_ETIQUETA_INICIAL = "Seleccione un envío de la tabla para visualizar su etiqueta de despacho.";

    @FXML private TextField txtBuscar;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Envio> tablaEnvios;
    @FXML private TableColumn<Envio, String> colCodigo;
    @FXML private TableColumn<Envio, String> colTipo;
    @FXML private TableColumn<Envio, String> colRemitente;
    @FXML private TableColumn<Envio, String> colDestinatario;
    @FXML private TableColumn<Envio, String> colDestino;
    @FXML private TableColumn<Envio, String> colPeso;
    @FXML private TableColumn<Envio, String> colEstado;
    @FXML private TableColumn<Envio, Integer> colHoras;
    @FXML private TableColumn<Envio, String> colTarifa;

    @FXML private Label lblEtiqueta;
    @FXML private TextField txtDescuento;
    @FXML private Button btnCalcularDescuento;
    @FXML private Label lblTarifaDescuento;
    @FXML private Label lblMensaje;

    private EnvioRepository envioRepository;
    private RemitenteRepository remitenteRepository;
    private List<Envio> listaCompleta = new ArrayList<>();
    private final ObservableList<Envio> datosTabla = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoEnvio()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colRemitente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRemitente().toString()));
        colDestinatario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDestinatario()));
        colDestino.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDestinoCiudad()));
        colPeso.setCellValueFactory(c -> new SimpleStringProperty(formatearPeso(c.getValue().getPesoKg())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getDescripcion()));
        colHoras.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().estimarHorasTransito()));
        colTarifa.setCellValueFactory(c -> new SimpleStringProperty(formatearTarifa(c.getValue().calcularTarifaDespacho())));

        tablaEnvios.setItems(datosTabla);
        tablaEnvios.setPlaceholder(new Label("No hay envíos registrados."));

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro(actual));
        tablaEnvios.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> actualizarDetalle(actual));

        mostrarInfo("Sistema listo para gestionar encomiendas y despachos.");
    }

    public void inicializarRepositorios(EnvioRepository envioRepository, RemitenteRepository remitenteRepository) {
        if (envioRepository == null || remitenteRepository == null) {
            throw new IllegalArgumentException("Los repositorios son obligatorios.");
        }
        this.envioRepository = envioRepository;
        this.remitenteRepository = remitenteRepository;
        cargarEnvios();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un envío de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un envío de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar envío " + seleccionado.getCodigoEnvio());
        confirmacion.setContentText("¿Está seguro de eliminar el envío seleccionado?");
        confirmacion.initOwner(tablaEnvios.getScene().getWindow());

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }

        try {
            envioRepository.eliminar(seleccionado.getId());
            cargarEnvios();
            mostrarExito("Envío " + seleccionado.getCodigoEnvio() + " eliminado correctamente.");
        } catch (ValidacionEnvioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCalcularDescuento() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un envío de la tabla para calcular el descuento.");
            return;
        }
        try {
            String texto = txtDescuento.getText();
            if (texto == null || texto.isBlank()) {
                throw new ValidacionEnvioException("Ingrese un porcentaje de descuento entre 0 y 30.");
            }
            double porcentaje = Double.parseDouble(texto.trim().replace(',', '.'));
            double tarifaFinal = seleccionado.calcularTarifaDespacho(porcentaje);
            String resultado = formatearTarifa(tarifaFinal);
            lblTarifaDescuento.setText("Tarifa con " + String.format(LOCALE_CL, "%.1f%%", porcentaje) + ": " + resultado);
            mostrarInfo("Descuento calculado para " + seleccionado.getCodigoEnvio() + ": " + resultado);
        } catch (NumberFormatException e) {
            lblTarifaDescuento.setText("");
            mostrarError("El porcentaje de descuento debe ser un número válido.");
        } catch (ValidacionEnvioException e) {
            lblTarifaDescuento.setText("");
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(Envio envioEnEdicion) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_FORMULARIO_FXML));
            Parent raiz = loader.load();

            EnvioFormController formController = loader.getController();
            formController.configurar(envioRepository, remitenteRepository, envioEnEdicion);

            Scene scene = new Scene(raiz);
            scene.getStylesheets().add(getClass().getResource(RUTA_CSS).toExternalForm());

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaEnvios.getScene().getWindow());
            if (envioEnEdicion == null) {
                modal.setTitle("AustralPack Logística — Nuevo envío");
            } else {
                modal.setTitle("AustralPack Logística — Editar envío " + envioEnEdicion.getCodigoEnvio());
            }
            modal.setResizable(true);
            modal.setMinWidth(600);
            modal.setMinHeight(560);
            modal.setScene(scene);
            modal.showAndWait();

            if (formController.isGuardado()) {
                cargarEnvios();
                if (envioEnEdicion == null) {
                    mostrarExito("Envío registrado correctamente.");
                } else {
                    mostrarExito("Envío " + envioEnEdicion.getCodigoEnvio() + " actualizado correctamente.");
                }
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario de envío: " + e.getMessage());
        }
    }

    private void cargarEnvios() {
        if (envioRepository == null) {
            return;
        }
        try {
            listaCompleta = envioRepository.obtenerTodos();
            aplicarFiltro(txtBuscar.getText());
        } catch (PersistenciaException e) {
            listaCompleta.clear();
            datosTabla.clear();
            mostrarError(e.getMessage());
        }
    }

    private void aplicarFiltro(String criterio) {
        if (envioRepository == null) {
            return;
        }
        List<Envio> filtrados = envioRepository.filtrar(listaCompleta, criterio);
        datosTabla.setAll(filtrados);
    }

    private void actualizarDetalle(Envio seleccionado) {
        txtDescuento.clear();
        lblTarifaDescuento.setText("");
        if (seleccionado == null) {
            lblEtiqueta.setText(TEXTO_ETIQUETA_INICIAL);
        } else {
            lblEtiqueta.setText(seleccionado.generarEtiquetaDespacho());
        }
    }

    private String formatearPeso(double pesoKg) {
        return String.format(LOCALE_CL, "%,.2f kg", pesoKg);
    }

    private String formatearTarifa(double tarifa) {
        return String.format(LOCALE_CL, "$%,.0f", tarifa);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarMensaje(String mensaje, String claseCss) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-error", "mensaje-info");
        lblMensaje.getStyleClass().add(claseCss);
        lblMensaje.setText(mensaje);
    }
}

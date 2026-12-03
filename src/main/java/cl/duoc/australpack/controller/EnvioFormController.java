package cl.duoc.australpack.controller;

import cl.duoc.australpack.exception.PersistenciaException;
import cl.duoc.australpack.exception.ValidacionEnvioException;
import cl.duoc.australpack.model.CargaPaletizada;
import cl.duoc.australpack.model.CargaRefrigerada;
import cl.duoc.australpack.model.Envio;
import cl.duoc.australpack.model.EstadoEnvio;
import cl.duoc.australpack.model.PaqueteEstandar;
import cl.duoc.australpack.model.Remitente;
import cl.duoc.australpack.repository.EnvioRepository;
import cl.duoc.australpack.repository.RemitenteRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.util.List;

public class EnvioFormController {

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<EstadoEnvio> cbEstado;
    @FXML private TextField txtDestinatario;
    @FXML private TextField txtDestinoCiudad;
    @FXML private TextField txtPesoKg;

    @FXML private ComboBox<String> cbTipoEmbalaje;
    @FXML private TextField txtTemperatura;
    @FXML private TextField txtCantidadPallets;

    @FXML private ComboBox<Remitente> cbRemitente;
    @FXML private TextField txtRutRemitente;
    @FXML private TextField txtNombreRemitente;
    @FXML private TextField txtTelefonoRemitente;
    @FXML private Button btnGuardarRemitente;

    @FXML private Label lblMensaje;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private EnvioRepository envioRepository;
    private RemitenteRepository remitenteRepository;
    private Envio envioEnEdicion;
    private boolean guardado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                PaqueteEstandar.TIPO,
                CargaRefrigerada.TIPO,
                CargaPaletizada.TIPO
        ));
        cbTipoEmbalaje.setItems(FXCollections.observableArrayList(
                PaqueteEstandar.EMBALAJE_SOBRE_LIVIANO,
                PaqueteEstandar.EMBALAJE_CAJA_ESTANDAR,
                PaqueteEstandar.EMBALAJE_FRAGIL
        ));
        cbEstado.setItems(FXCollections.observableArrayList(EstadoEnvio.values()));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();
    }

    public void configurar(EnvioRepository envioRepository, RemitenteRepository remitenteRepository, Envio envioEnEdicion) {
        if (envioRepository == null || remitenteRepository == null) {
            throw new IllegalArgumentException("Los repositorios son obligatorios.");
        }
        this.envioRepository = envioRepository;
        this.remitenteRepository = remitenteRepository;
        this.envioEnEdicion = envioEnEdicion;
        this.guardado = false;

        cargarRemitentes(null);

        if (envioEnEdicion == null) {
            lblTituloFormulario.setText("Registrar nuevo envío");
            cbTipo.setDisable(false);
            txtCodigo.setDisable(false);
            cbEstado.setValue(EstadoEnvio.RECEPCIONADO);
            cbEstado.setDisable(true);
            mostrarInfo("Complete los datos para registrar un nuevo envío.");
        } else {
            lblTituloFormulario.setText("Editar envío " + envioEnEdicion.getCodigoEnvio());
            cbTipo.setValue(envioEnEdicion.getTipo());
            cbTipo.setDisable(true);
            txtCodigo.setText(envioEnEdicion.getCodigoEnvio());
            txtCodigo.setDisable(true);
            cbEstado.setValue(envioEnEdicion.getEstado());
            cbEstado.setDisable(false);
            txtDestinatario.setText(envioEnEdicion.getDestinatario());
            txtDestinoCiudad.setText(envioEnEdicion.getDestinoCiudad());
            txtPesoKg.setText(String.valueOf(envioEnEdicion.getPesoKg()));
            cbRemitente.setValue(envioEnEdicion.getRemitente());

            if (envioEnEdicion instanceof PaqueteEstandar paquete) {
                cbTipoEmbalaje.setValue(paquete.getTipoEmbalaje());
            } else if (envioEnEdicion instanceof CargaRefrigerada refrigerada) {
                txtTemperatura.setText(String.valueOf(refrigerada.getTemperaturaC()));
            } else if (envioEnEdicion instanceof CargaPaletizada paletizada) {
                txtCantidadPallets.setText(String.valueOf(paletizada.getCantidadPallets()));
            }
            mostrarInfo("Edite los datos permitidos del envío y presione Guardar.");
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onGuardarRemitente() {
        try {
            Remitente nuevo = new Remitente(
                    txtRutRemitente.getText(),
                    txtNombreRemitente.getText(),
                    txtTelefonoRemitente.getText()
            );
            remitenteRepository.registrar(nuevo);
            cargarRemitentes(nuevo);
            txtRutRemitente.clear();
            txtNombreRemitente.clear();
            txtTelefonoRemitente.clear();
            mostrarExito("Remitente " + nuevo.getNombreCompleto() + " registrado y seleccionado.");
        } catch (ValidacionEnvioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            Envio envio = construirEnvioDesdeFormulario();
            if (envioEnEdicion == null) {
                envioRepository.registrar(envio);
            } else {
                envioRepository.actualizar(envio);
            }
            guardado = true;
            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarError("Verifique los campos numéricos del formulario.");
        } catch (ValidacionEnvioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cargarRemitentes(Remitente seleccionado) {
        try {
            List<Remitente> remitentes = remitenteRepository.obtenerTodos();
            cbRemitente.setItems(FXCollections.observableArrayList(remitentes));
            if (seleccionado != null) {
                cbRemitente.setValue(seleccionado);
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esEstandar = PaqueteEstandar.TIPO.equals(tipo);
        boolean esRefrigerada = CargaRefrigerada.TIPO.equals(tipo);
        boolean esPaletizada = CargaPaletizada.TIPO.equals(tipo);

        cbTipoEmbalaje.setDisable(!esEstandar);
        if (!esEstandar) {
            cbTipoEmbalaje.setValue(null);
        }

        txtTemperatura.setDisable(!esRefrigerada);
        if (!esRefrigerada) {
            txtTemperatura.clear();
        }

        txtCantidadPallets.setDisable(!esPaletizada);
        if (!esPaletizada) {
            txtCantidadPallets.clear();
        }
    }

    private Envio construirEnvioDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionEnvioException("Seleccione el tipo de envío.");
        }

        String codigo = txtCodigo.getText();
        EstadoEnvio estado = cbEstado.getValue();
        String destinatario = txtDestinatario.getText();
        String ciudad = txtDestinoCiudad.getText();
        double pesoKg = leerDecimal(txtPesoKg.getText(), "El peso debe ser un número decimal válido.");
        Remitente remitente = cbRemitente.getValue();

        if (PaqueteEstandar.TIPO.equals(tipo)) {
            String embalaje = cbTipoEmbalaje.getValue();
            if (envioEnEdicion == null) {
                return new PaqueteEstandar(codigo, destinatario, ciudad, pesoKg, remitente, embalaje);
            }
            return new PaqueteEstandar(envioEnEdicion.getId(), envioEnEdicion.getCodigoEnvio(),
                    destinatario, ciudad, pesoKg, estado, remitente, embalaje);
        }

        if (CargaRefrigerada.TIPO.equals(tipo)) {
            int temperatura = leerEntero(txtTemperatura.getText(), "La temperatura debe ser un número entero válido.");
            if (envioEnEdicion == null) {
                return new CargaRefrigerada(codigo, destinatario, ciudad, pesoKg, remitente, temperatura);
            }
            return new CargaRefrigerada(envioEnEdicion.getId(), envioEnEdicion.getCodigoEnvio(),
                    destinatario, ciudad, pesoKg, estado, remitente, temperatura);
        }

        if (CargaPaletizada.TIPO.equals(tipo)) {
            int pallets = leerEntero(txtCantidadPallets.getText(), "La cantidad de pallets debe ser un número entero válido.");
            if (envioEnEdicion == null) {
                return new CargaPaletizada(codigo, destinatario, ciudad, pesoKg, remitente, pallets);
            }
            return new CargaPaletizada(envioEnEdicion.getId(), envioEnEdicion.getCodigoEnvio(),
                    destinatario, ciudad, pesoKg, estado, remitente, pallets);
        }

        throw new ValidacionEnvioException("Tipo de envío no válido.");
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionEnvioException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionEnvioException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionEnvioException(mensajeError);
        }
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacionEnvioException(mensajeError);
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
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

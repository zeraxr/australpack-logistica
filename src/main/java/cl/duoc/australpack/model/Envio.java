package cl.duoc.australpack.model;

import cl.duoc.australpack.exception.ValidacionEnvioException;
import java.util.Locale;

public abstract class Envio implements Despachable {

    private static final double PESO_MINIMO = 0.1;
    private static final double PESO_MAXIMO = 500.0;
    private static final double DESCUENTO_MINIMO = 0.0;
    private static final double DESCUENTO_MAXIMO = 30.0;

    private int id;
    private final String codigoEnvio;
    private String destinatario;
    private String destinoCiudad;
    private double pesoKg;
    private EstadoEnvio estado;
    private Remitente remitente;

    protected Envio(String codigoEnvio, String destinatario, String destinoCiudad, double pesoKg, Remitente remitente) {
        this.codigoEnvio = validarYLimpiarCodigo(codigoEnvio);
        setDestinatario(destinatario);
        setDestinoCiudad(destinoCiudad);
        setPesoKg(pesoKg);
        setEstado(EstadoEnvio.RECEPCIONADO);
        setRemitente(remitente);
    }

    protected Envio(int id, String codigoEnvio, String destinatario, String destinoCiudad, double pesoKg,
                    EstadoEnvio estado, Remitente remitente) {
        setId(id);
        this.codigoEnvio = validarYLimpiarCodigo(codigoEnvio);
        setDestinatario(destinatario);
        setDestinoCiudad(destinoCiudad);
        setPesoKg(pesoKg);
        setEstado(estado);
        setRemitente(remitente);
    }

    private String validarYLimpiarCodigo(String codigoEnvio) {
        if (codigoEnvio == null || codigoEnvio.isBlank()) {
            throw new ValidacionEnvioException("El código de envío es obligatorio.");
        }
        String codigoLimpio = codigoEnvio.trim();
        validarCodigo(codigoLimpio);
        return codigoLimpio;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new ValidacionEnvioException("El identificador del envío no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoEnvio() {
        return codigoEnvio;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        if (destinatario == null || destinatario.trim().length() < 3) {
            throw new ValidacionEnvioException("El destinatario debe tener al menos 3 caracteres.");
        }
        this.destinatario = destinatario.trim();
    }

    public String getDestinoCiudad() {
        return destinoCiudad;
    }

    public void setDestinoCiudad(String destinoCiudad) {
        if (destinoCiudad == null || destinoCiudad.trim().length() < 3) {
            throw new ValidacionEnvioException("La ciudad de destino debe tener al menos 3 caracteres.");
        }
        this.destinoCiudad = destinoCiudad.trim();
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg < PESO_MINIMO || pesoKg > PESO_MAXIMO) {
            throw new ValidacionEnvioException("El peso debe estar entre 0.1 y 500.0 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public EstadoEnvio getEstado() {
        return estado;
    }

    public void setEstado(EstadoEnvio estado) {
        if (estado == null) {
            throw new ValidacionEnvioException("El estado del envío es obligatorio.");
        }
        this.estado = estado;
    }

    public Remitente getRemitente() {
        return remitente;
    }

    public void setRemitente(Remitente remitente) {
        if (remitente == null) {
            throw new ValidacionEnvioException("El remitente es obligatorio.");
        }
        this.remitente = remitente;
    }

    public double calcularTarifaDespacho(double porcentajeDescuento) {
        if (porcentajeDescuento < DESCUENTO_MINIMO || porcentajeDescuento > DESCUENTO_MAXIMO) {
            throw new ValidacionEnvioException("El porcentaje de descuento debe estar entre 0.0 y 30.0.");
        }
        double tarifaBase = calcularTarifaDespacho();
        return tarifaBase - (tarifaBase * (porcentajeDescuento / 100.0));
    }

    protected String formatearEtiqueta(String alerta) {
        String tarifaFormateada = String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", calcularTarifaDespacho());
        return codigoEnvio + " | Destino: " + destinoCiudad + " | " + alerta + " | Tarifa: " + tarifaFormateada;
    }

    protected abstract void validarCodigo(String codigoEnvio);

    public abstract String getTipo();

    public abstract double calcularTarifaDespacho();
}

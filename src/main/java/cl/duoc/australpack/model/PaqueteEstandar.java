package cl.duoc.australpack.model;

import cl.duoc.australpack.exception.ValidacionEnvioException;

public class PaqueteEstandar extends Envio {

    public static final String TIPO = "Paquete Estándar";
    public static final String EMBALAJE_SOBRE_LIVIANO = "Sobre liviano";
    public static final String EMBALAJE_CAJA_ESTANDAR = "Caja estándar";
    public static final String EMBALAJE_FRAGIL = "Embalaje frágil";

    private static final String PATRON_CODIGO = "^EST-\\d{4}$";
    private static final double TARIFA_BASE = 8000;
    private static final double RECARGO_FRAGIL = 3500;
    private static final double DESCUENTO_SOBRE = 1500;
    private static final int HORAS_TRANSITO = 24;

    private String tipoEmbalaje;

    public PaqueteEstandar(String codigoEnvio, String destinatario, String destinoCiudad, double pesoKg,
                           Remitente remitente, String tipoEmbalaje) {
        super(codigoEnvio, destinatario, destinoCiudad, pesoKg, remitente);
        setTipoEmbalaje(tipoEmbalaje);
    }

    public PaqueteEstandar(int id, String codigoEnvio, String destinatario, String destinoCiudad, double pesoKg,
                           EstadoEnvio estado, Remitente remitente, String tipoEmbalaje) {
        super(id, codigoEnvio, destinatario, destinoCiudad, pesoKg, estado, remitente);
        setTipoEmbalaje(tipoEmbalaje);
    }

    public String getTipoEmbalaje() {
        return tipoEmbalaje;
    }

    public void setTipoEmbalaje(String tipoEmbalaje) {
        if (tipoEmbalaje == null || tipoEmbalaje.isBlank()) {
            throw new ValidacionEnvioException("El tipo de embalaje es obligatorio.");
        }
        String valor = tipoEmbalaje.trim();
        if (!EMBALAJE_SOBRE_LIVIANO.equals(valor)
                && !EMBALAJE_CAJA_ESTANDAR.equals(valor)
                && !EMBALAJE_FRAGIL.equals(valor)) {
            throw new ValidacionEnvioException(
                    "El tipo de embalaje debe ser: Sobre liviano, Caja estándar o Embalaje frágil.");
        }
        this.tipoEmbalaje = valor;
    }

    @Override
    protected void validarCodigo(String codigoEnvio) {
        if (codigoEnvio == null || !codigoEnvio.matches(PATRON_CODIGO)) {
            throw new ValidacionEnvioException("El código de paquete estándar debe tener formato EST-0000.");
        }
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularTarifaDespacho() {
        if (EMBALAJE_FRAGIL.equals(tipoEmbalaje)) {
            return TARIFA_BASE + RECARGO_FRAGIL;
        }
        if (EMBALAJE_SOBRE_LIVIANO.equals(tipoEmbalaje)) {
            return TARIFA_BASE - DESCUENTO_SOBRE;
        }
        return TARIFA_BASE;
    }

    @Override
    public int estimarHorasTransito() {
        return HORAS_TRANSITO;
    }

    @Override
    public String generarEtiquetaDespacho() {
        String alerta;
        if (EMBALAJE_FRAGIL.equals(tipoEmbalaje)) {
            alerta = "MANIPULAR CON CUIDADO";
        } else {
            alerta = "DESPACHO ESTÁNDAR";
        }
        return formatearEtiqueta(alerta);
    }
}

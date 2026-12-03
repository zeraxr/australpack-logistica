package cl.duoc.australpack.model;

import cl.duoc.australpack.exception.ValidacionEnvioException;

public class CargaRefrigerada extends Envio {

    public static final String TIPO = "Carga Refrigerada";

    private static final String PATRON_CODIGO = "^REF-\\d{4}$";
    private static final int TEMP_MINIMA = -25;
    private static final int TEMP_MAXIMA = 10;
    private static final double TARIFA_BASE = 18000;
    private static final double RECARGO_CONGELADO = 6000;
    private static final int HORAS_TRANSITO = 12;

    private int temperaturaC;

    public CargaRefrigerada(String codigoEnvio, String destinatario, String destinoCiudad, double pesoKg,
                            Remitente remitente, int temperaturaC) {
        super(codigoEnvio, destinatario, destinoCiudad, pesoKg, remitente);
        setTemperaturaC(temperaturaC);
    }

    public CargaRefrigerada(int id, String codigoEnvio, String destinatario, String destinoCiudad, double pesoKg,
                            EstadoEnvio estado, Remitente remitente, int temperaturaC) {
        super(id, codigoEnvio, destinatario, destinoCiudad, pesoKg, estado, remitente);
        setTemperaturaC(temperaturaC);
    }

    public int getTemperaturaC() {
        return temperaturaC;
    }

    public void setTemperaturaC(int temperaturaC) {
        if (temperaturaC < TEMP_MINIMA || temperaturaC > TEMP_MAXIMA) {
            throw new ValidacionEnvioException("La temperatura debe estar entre -25 y 10 °C.");
        }
        this.temperaturaC = temperaturaC;
    }

    @Override
    protected void validarCodigo(String codigoEnvio) {
        if (codigoEnvio == null || !codigoEnvio.matches(PATRON_CODIGO)) {
            throw new ValidacionEnvioException("El código de carga refrigerada debe tener formato REF-0000.");
        }
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularTarifaDespacho() {
        double tarifa = TARIFA_BASE;
        if (temperaturaC < 0) {
            tarifa += RECARGO_CONGELADO;
        }
        return tarifa;
    }

    @Override
    public int estimarHorasTransito() {
        return HORAS_TRANSITO;
    }

    @Override
    public String generarEtiquetaDespacho() {
        String alerta = "CADENA DE FRÍO " + temperaturaC + "°C";
        return formatearEtiqueta(alerta);
    }
}

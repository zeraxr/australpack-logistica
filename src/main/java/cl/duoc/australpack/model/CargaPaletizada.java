package cl.duoc.australpack.model;

import cl.duoc.australpack.exception.ValidacionEnvioException;

public class CargaPaletizada extends Envio {

    public static final String TIPO = "Carga Paletizada";

    private static final String PATRON_CODIGO = "^PAL-\\d{4}$";
    private static final int PALLETS_MINIMOS = 1;
    private static final int PALLETS_MAXIMOS = 10;
    private static final double TARIFA_BASE = 35000;
    private static final double TARIFA_POR_PALLET = 12000;
    private static final int HORAS_TRANSITO = 48;

    private int cantidadPallets;

    public CargaPaletizada(String codigoEnvio, String destinatario, String destinoCiudad, double pesoKg,
                           Remitente remitente, int cantidadPallets) {
        super(codigoEnvio, destinatario, destinoCiudad, pesoKg, remitente);
        setCantidadPallets(cantidadPallets);
    }

    public CargaPaletizada(int id, String codigoEnvio, String destinatario, String destinoCiudad, double pesoKg,
                           EstadoEnvio estado, Remitente remitente, int cantidadPallets) {
        super(id, codigoEnvio, destinatario, destinoCiudad, pesoKg, estado, remitente);
        setCantidadPallets(cantidadPallets);
    }

    public int getCantidadPallets() {
        return cantidadPallets;
    }

    public void setCantidadPallets(int cantidadPallets) {
        if (cantidadPallets < PALLETS_MINIMOS || cantidadPallets > PALLETS_MAXIMOS) {
            throw new ValidacionEnvioException("La cantidad de pallets debe estar entre 1 y 10.");
        }
        this.cantidadPallets = cantidadPallets;
    }

    @Override
    protected void validarCodigo(String codigoEnvio) {
        if (codigoEnvio == null || !codigoEnvio.matches(PATRON_CODIGO)) {
            throw new ValidacionEnvioException("El código de carga paletizada debe tener formato PAL-0000.");
        }
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularTarifaDespacho() {
        return TARIFA_BASE + (TARIFA_POR_PALLET * cantidadPallets);
    }

    @Override
    public int estimarHorasTransito() {
        return HORAS_TRANSITO;
    }

    @Override
    public String generarEtiquetaDespacho() {
        String alerta = "REQUIERE GRÚA HORQUILLA — " + cantidadPallets + " PALLETS";
        return formatearEtiqueta(alerta);
    }
}

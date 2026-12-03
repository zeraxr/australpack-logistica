package cl.duoc.australpack.model;

import cl.duoc.australpack.exception.ValidacionEnvioException;

public enum EstadoEnvio {

    RECEPCIONADO("Recepcionado"),
    EN_TRANSITO("En tránsito"),
    EN_REPARTO("En reparto"),
    ENTREGADO("Entregado");

    private final String descripcion;

    EstadoEnvio(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static EstadoEnvio desdeDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new ValidacionEnvioException("El estado del envío es obligatorio.");
        }
        String texto = descripcion.trim();
        for (EstadoEnvio estado : values()) {
            if (estado.descripcion.equalsIgnoreCase(texto)) {
                return estado;
            }
        }
        throw new ValidacionEnvioException("Estado de envío inválido: " + descripcion);
    }

    @Override
    public String toString() {
        return descripcion;
    }
}

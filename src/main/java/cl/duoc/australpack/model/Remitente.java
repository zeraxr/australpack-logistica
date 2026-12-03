package cl.duoc.australpack.model;

import cl.duoc.australpack.exception.ValidacionEnvioException;
import java.util.Objects;

public class Remitente {

    private static final String PATRON_RUT = "^(\\d{1,2}\\.\\d{3}\\.\\d{3}|\\d{7,8})-[0-9Kk]$";
    private static final String PATRON_TELEFONO = "^\\d{9}$";

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Remitente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new ValidacionEnvioException("El RUT del remitente es obligatorio.");
        }
        String rutLimpio = rut.trim();
        if (!rutLimpio.matches(PATRON_RUT)) {
            throw new ValidacionEnvioException("El RUT del remitente debe tener un formato chileno válido.");
        }
        this.rut = rutLimpio.toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new ValidacionEnvioException("El nombre completo del remitente debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new ValidacionEnvioException("El teléfono del remitente es obligatorio.");
        }
        String telefonoLimpio = telefono.trim();
        if (!telefonoLimpio.matches(PATRON_TELEFONO)) {
            throw new ValidacionEnvioException("El teléfono del remitente debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefonoLimpio;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Remitente otro)) {
            return false;
        }
        return Objects.equals(rut, otro.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}

package es.uclm.esi.iso2.parking.dominio.excepciones;

/**
 * Excepción base del dominio: los datos de la estancia no son válidos.
 */
public class EstanciaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public EstanciaInvalidaException(String mensaje) {
        super(mensaje);
    }
}

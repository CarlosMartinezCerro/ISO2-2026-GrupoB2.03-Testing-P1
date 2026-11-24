package es.uclm.esi.iso2.parking.ui;

/** Se lanza cuando la entrada se ha agotado (p. ej. Ctrl+D / fin de fichero). */
public class FinDeEntradaException extends Exception {

    private static final long serialVersionUID = 1L;

    public FinDeEntradaException() {
        super("No hay más datos de entrada.");
    }
}

package es.uclm.esi.iso2.parking.ui;

import java.io.PrintStream;

/** Escribe en un PrintStream (System.out / System.err por defecto). */
public class SalidaPantalla implements ISalida {

    private final PrintStream out;
    private final PrintStream err;

    public SalidaPantalla() {
        this(System.out, System.err);
    }

    public SalidaPantalla(PrintStream out, PrintStream err) {
        this.out = out;
        this.err = err;
    }

    @Override
    public void escribir(String mensaje) {
        out.print(mensaje);
        out.flush();
    }

    @Override
    public void escribirLinea(String mensaje) {
        out.println(mensaje);
    }

    @Override
    public void escribirError(String mensaje) {
        err.println("ERROR: " + mensaje);
    }
}

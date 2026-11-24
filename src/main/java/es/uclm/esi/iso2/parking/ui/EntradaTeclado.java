package es.uclm.esi.iso2.parking.ui;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Lee líneas de un InputStream (System.in por defecto). */
public class EntradaTeclado implements IEntrada {

    private final Scanner scanner;

    public EntradaTeclado() {
        this(System.in);
    }

    public EntradaTeclado(InputStream in) {
        this.scanner = new Scanner(in, StandardCharsets.UTF_8);
    }

    @Override
    public String leerLinea() throws FinDeEntradaException {
        if (!scanner.hasNextLine()) {
            throw new FinDeEntradaException();
        }
        return scanner.nextLine().trim();
    }
}

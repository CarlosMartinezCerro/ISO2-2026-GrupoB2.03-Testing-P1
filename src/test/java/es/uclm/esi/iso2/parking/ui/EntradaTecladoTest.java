package es.uclm.esi.iso2.parking.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Caso UI8 (apartado 8) y pruebas complementarias de EntradaTeclado y SalidaPantalla. */
@DisplayName("EntradaTeclado")
class EntradaTecladoTest {

    private static EntradaTeclado entradaCon(String texto) {
        return new EntradaTeclado(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("UI8: leerLinea() sin datos (!hasNextLine() = V) -> FinDeEntradaException")
    void ui8() {
        EntradaTeclado entrada = entradaCon("");
        assertThrows(FinDeEntradaException.class, entrada::leerLinea);
    }

    // ---------------------------------------------------------------- Complementarios

    @Test
    @DisplayName("Complementario: leerLinea() devuelve la línea sin espacios y luego se agota")
    void complementarioLeerLinea() throws FinDeEntradaException {
        EntradaTeclado entrada = entradaCon("  24/11/2026 10:00  \n");
        assertEquals("24/11/2026 10:00", entrada.leerLinea());
        assertThrows(FinDeEntradaException.class, entrada::leerLinea);
    }

    @Test
    @DisplayName("Complementario: SalidaPantalla escribe en out y los errores en err con el prefijo ERROR")
    void complementarioSalidaPantalla() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        SalidaPantalla salida = new SalidaPantalla(new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
        salida.escribir("a");
        salida.escribirLinea("b");
        salida.escribirError("c");
        assertEquals("ab" + System.lineSeparator(), out.toString(StandardCharsets.UTF_8));
        assertEquals("ERROR: c" + System.lineSeparator(), err.toString(StandardCharsets.UTF_8));
    }
}

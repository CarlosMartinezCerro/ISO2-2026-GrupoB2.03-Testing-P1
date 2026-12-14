package es.uclm.esi.iso2.parking.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.uclm.esi.iso2.parking.dominio.CalculadoraCoste;
import es.uclm.esi.iso2.parking.ui.Consola;
import es.uclm.esi.iso2.parking.ui.EntradaTeclado;
import es.uclm.esi.iso2.parking.ui.SalidaPantalla;

/**
 * Caso UI9 (apartado 8): el programa completo con EntradaTeclado y SalidaPantalla
 * sobre flujos en memoria, más el caso opcional de entrada vacía.
 */
@DisplayName("ControladorParking")
class ControladorParkingTest {

    private ByteArrayOutputStream out;
    private ByteArrayOutputStream err;

    @BeforeEach
    void setUp() {
        out = new ByteArrayOutputStream();
        err = new ByteArrayOutputStream();
    }

    private void ejecutarCon(String... lineas) {
        String texto = lineas.length == 0 ? "" : String.join("\n", lineas) + "\n";
        EntradaTeclado entrada = new EntradaTeclado(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)));
        SalidaPantalla salida = new SalidaPantalla(new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
        new ControladorParking(new Consola(entrada, salida), new CalculadoraCoste()).ejecutar();
    }

    private String salidaEstandar() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private String salidaError() {
        return err.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("UI9: ejecutar() con \"hola\", dos estancias y \"s\"/\"n\" -> un error, 1,50, 0,00 y \"Fin del programa\"")
    void ui9() {
        ejecutarCon("hola",
                "24/11/2026 10:00", "24/11/2026 11:00",
                "s",
                "24/11/2026 10:00", "24/11/2026 10:00",
                "n");

        String salida = salidaEstandar();
        String errores = salidaError();

        // Un único error, por la fecha "hola" (catch de procesarEstancia)
        assertEquals(1, errores.split("ERROR:", -1).length - 1, errores);
        assertTrue(errores.contains("'hola' no es una fecha/hora válida"), errores);
        // Las dos estancias: 60 min -> 1,50 y 0 min -> 0,00
        assertTrue(salida.contains("1,50"), salida);
        assertTrue(salida.contains("0,00"), salida);
        assertTrue(salida.indexOf("1,50") < salida.lastIndexOf("0,00"), "Los importes no salen en orden");
        assertTrue(salida.contains("Fin del programa."), salida);
    }

    @Test
    @DisplayName("UI9 (opcional): ejecutar() con la entrada vacía -> catch de FinDeEntradaException y \"Fin del programa\"")
    void ejecutarConEntradaVacia() {
        ejecutarCon();

        String salida = salidaEstandar();
        assertTrue(salida.contains("Fin del programa."), salida);
        assertFalse(salida.contains("Coste total"), salida);
        assertEquals("", salidaError());
    }

    // ---------------------------------------------------------------- Complementarios

    @Test
    @DisplayName("Complementario: Main.main con System.in vacío termina con \"Fin del programa\"")
    void complementarioMain() throws Exception {
        InputStream inOriginal = System.in;
        PrintStream outOriginal = System.out;
        try {
            System.setIn(new ByteArrayInputStream(new byte[0]));
            System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(inOriginal);
            System.setOut(outOriginal);
        }
        assertTrue(salidaEstandar().contains("Fin del programa."));

        // El constructor privado solo existe para impedir instancias
        Constructor<Main> constructor = Main.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        constructor.newInstance();
    }
}

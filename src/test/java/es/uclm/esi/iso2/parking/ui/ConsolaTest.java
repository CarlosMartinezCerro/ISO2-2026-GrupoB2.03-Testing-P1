package es.uclm.esi.iso2.parking.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Casos de la consola: UI1-UI7 (apartado 8) y MC15, MC16 y MC19 (apartado 9).
 * Se usan dobles de IEntrada e ISalida para no depender del teclado ni de la pantalla.
 */
@DisplayName("Consola - decisiones y MC/DC")
class ConsolaTest {

    /** Doble de IEntrada: devuelve las líneas indicadas y después lanza FinDeEntradaException. */
    static class EntradaFalsa implements IEntrada {
        private final Deque<String> lineas;

        EntradaFalsa(String... lineas) {
            this.lineas = new ArrayDeque<>(Arrays.asList(lineas));
        }

        @Override
        public String leerLinea() throws FinDeEntradaException {
            if (lineas.isEmpty()) {
                throw new FinDeEntradaException();
            }
            return lineas.poll();
        }
    }

    /** Doble de ISalida: guarda lo que se escribe para poder comprobarlo. */
    static class SalidaFalsa implements ISalida {
        final List<String> escrito = new ArrayList<>();
        final List<String> lineas = new ArrayList<>();
        final List<String> errores = new ArrayList<>();

        @Override
        public void escribir(String mensaje) {
            escrito.add(mensaje);
        }

        @Override
        public void escribirLinea(String mensaje) {
            lineas.add(mensaje);
        }

        @Override
        public void escribirError(String mensaje) {
            errores.add(mensaje);
        }
    }

    private SalidaFalsa salida;

    private Consola consolaCon(String... lineas) {
        salida = new SalidaFalsa();
        return new Consola(new EntradaFalsa(lineas), salida);
    }

    @Test
    @DisplayName("UI1: pedirFechaHora con línea vacía -> fecha y hora actuales, al minuto")
    void ui1() throws Exception {
        Consola consola = consolaCon("");
        LocalDateTime antes = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime resultado = consola.pedirFechaHora("Entrada");
        LocalDateTime despues = LocalDateTime.now();

        assertFalse(resultado.isBefore(antes), "La fecha es anterior al momento de la llamada");
        assertFalse(resultado.isAfter(despues), "La fecha es posterior al momento de la llamada");
        assertEquals(0, resultado.getSecond());
        assertEquals(0, resultado.getNano());
    }

    @Test
    @DisplayName("UI2: pedirFechaHora con \"24/11/2026 10:00\" -> 24/11/2026 10:00")
    void ui2() throws Exception {
        Consola consola = consolaCon("24/11/2026 10:00");
        assertEquals(LocalDateTime.of(2026, 11, 24, 10, 0), consola.pedirFechaHora("Entrada"));
        assertEquals(1, salida.escrito.size());
        assertTrue(salida.escrito.get(0).startsWith("Entrada"));
    }

    @Test
    @DisplayName("UI3: parsearFechaHora(null) -> FormatoFechaInvalidoException")
    void ui3() {
        assertThrows(FormatoFechaInvalidoException.class, () -> Consola.parsearFechaHora(null));
    }

    @Test
    @DisplayName("UI4: parsearFechaHora(\"31/02/2026 10:00\") -> FormatoFechaInvalidoException")
    void ui4() {
        assertThrows(FormatoFechaInvalidoException.class, () -> Consola.parsearFechaHora("31/02/2026 10:00"));
    }

    @Test
    @DisplayName("UI5 / MC14: preguntarSiNo con \"s\" -> true")
    void ui5() throws Exception {
        assertTrue(consolaCon("s").preguntarSiNo("¿Otra?"));
        assertTrue(salida.errores.isEmpty());
    }

    @Test
    @DisplayName("UI6 / MC18: preguntarSiNo con \"n\" -> false")
    void ui6() throws Exception {
        assertFalse(consolaCon("n").preguntarSiNo("¿Otra?"));
        assertTrue(salida.errores.isEmpty());
    }

    @Test
    @DisplayName("UI7 / MC13 / MC17: preguntarSiNo con \"x\" y luego \"n\" -> un error y false")
    void ui7() throws Exception {
        assertFalse(consolaCon("x", "n").preguntarSiNo("¿Otra?"));
        assertEquals(1, salida.errores.size());
        assertEquals(2, salida.escrito.size(), "Debe volver a preguntar");
    }

    @Test
    @DisplayName("MC15: preguntarSiNo con \"si\" -> true")
    void mc15() throws Exception {
        assertTrue(consolaCon("si").preguntarSiNo("¿Otra?"));
    }

    @Test
    @DisplayName("MC16: preguntarSiNo con \"sí\" -> true")
    void mc16() throws Exception {
        assertTrue(consolaCon("sí").preguntarSiNo("¿Otra?"));
    }

    @Test
    @DisplayName("MC19: preguntarSiNo con \"no\" -> false")
    void mc19() throws Exception {
        assertFalse(consolaCon("no").preguntarSiNo("¿Otra?"));
    }

    // ---------------------------------------------------------------- Complementarios

    @Test
    @DisplayName("Complementario: mostrarImporte, mostrarMensaje y mostrarError")
    void complementarioMostrar() {
        Consola consola = consolaCon();
        consola.mostrarImporte("Coste: ", new BigDecimal("1.50"));
        consola.mostrarMensaje("Hola");
        consola.mostrarError("Fallo");
        assertTrue(salida.lineas.get(0).startsWith("Coste: 1,50"));
        assertEquals("Hola", salida.lineas.get(1));
        assertEquals(List.of("Fallo"), salida.errores);
    }

    @Test
    @DisplayName("Complementario: mensajes de FormatoFechaInvalidoException y FinDeEntradaException")
    void complementarioMensajes() {
        FormatoFechaInvalidoException e = assertThrows(FormatoFechaInvalidoException.class,
                () -> Consola.parsearFechaHora("hola"));
        assertEquals("'hola' no es una fecha/hora válida. Formato esperado: dd/MM/yyyy HH:mm", e.getMessage());
        assertEquals("No hay más datos de entrada.", new FinDeEntradaException().getMessage());
    }
}

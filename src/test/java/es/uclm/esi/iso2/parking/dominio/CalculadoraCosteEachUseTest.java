package es.uclm.esi.iso2.parking.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.uclm.esi.iso2.parking.dominio.excepciones.EstanciaInvalidaException;
import es.uclm.esi.iso2.parking.dominio.excepciones.FechaNulaException;
import es.uclm.esi.iso2.parking.dominio.excepciones.SalidaAnteriorAEntradaException;

/**
 * Casos each use (apartado 6 del Paso 2): EU1-EU13.
 * Cada valor de E, M y S aparece al menos una vez.
 */
@DisplayName("CalculadoraCoste - each use")
class CalculadoraCosteEachUseTest {

    // Valores de la variable E
    private static final LocalDateTime E2 = LocalDateTime.of(2026, 11, 24, 10, 0, 0);
    private static final LocalDateTime E3 = LocalDateTime.of(2026, 12, 31, 23, 50, 0);
    private static final LocalDateTime E4 = LocalDateTime.of(2028, 2, 28, 23, 30, 0);

    private CalculadoraCoste calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraCoste();
    }

    private void assertCoste(String esperado, LocalDateTime entrada, LocalDateTime salida)
            throws EstanciaInvalidaException {
        BigDecimal coste = calculadora.calcularCoste(entrada, salida);
        assertEquals(0, new BigDecimal(esperado).compareTo(coste),
                () -> "Se esperaba " + esperado + " y se obtuvo " + coste);
    }

    @Test
    @DisplayName("EU1: E2, M1 (salida null), S1 -> FechaNulaException")
    void eu1() {
        assertThrows(FechaNulaException.class, () -> calculadora.calcularCoste(E2, null));
    }

    @Test
    @DisplayName("EU2: E3, M2 (-1 min), S2 -> SalidaAnteriorAEntradaException")
    void eu2() {
        LocalDateTime salida = LocalDateTime.of(2026, 12, 31, 23, 49, 1);
        assertThrows(SalidaAnteriorAEntradaException.class, () -> calculadora.calcularCoste(E3, salida));
    }

    @Test
    @DisplayName("EU3: E4, M3 (0 min), S3 -> 0,00")
    void eu3() throws EstanciaInvalidaException {
        assertCoste("0.00", E4, LocalDateTime.of(2028, 2, 28, 23, 30, 59));
    }

    @Test
    @DisplayName("EU4: E1 (entrada null), M4, S1 -> FechaNulaException")
    void eu4() {
        LocalDateTime salida = LocalDateTime.of(2026, 11, 24, 10, 30, 0);
        assertThrows(FechaNulaException.class, () -> calculadora.calcularCoste(null, salida));
    }

    @Test
    @DisplayName("EU5: E2, M5 (31 min), S2 -> 0,10")
    void eu5() throws EstanciaInvalidaException {
        assertCoste("0.10", E2, LocalDateTime.of(2026, 11, 24, 10, 31, 1));
    }

    @Test
    @DisplayName("EU6: E3, M6 (60 min), S3 -> 1,55")
    void eu6() throws EstanciaInvalidaException {
        assertCoste("1.55", E3, LocalDateTime.of(2027, 1, 1, 0, 50, 59));
    }

    @Test
    @DisplayName("EU7: E4, M7 (429 min), S1 -> 19,95")
    void eu7() throws EstanciaInvalidaException {
        assertCoste("19.95", E4, LocalDateTime.of(2028, 2, 29, 6, 39, 0));
    }

    @Test
    @DisplayName("EU8: E2, M8 (430 min), S2 -> 20,00")
    void eu8() throws EstanciaInvalidaException {
        assertCoste("20.00", E2, LocalDateTime.of(2026, 11, 24, 17, 10, 1));
    }

    @Test
    @DisplayName("EU9: E3, M9 (1440 min), S3 -> 20,05")
    void eu9() throws EstanciaInvalidaException {
        assertCoste("20.05", E3, LocalDateTime.of(2027, 1, 1, 23, 50, 59));
    }

    @Test
    @DisplayName("EU10: E4, M10 (1441 min), S1 -> 20,05")
    void eu10() throws EstanciaInvalidaException {
        assertCoste("20.05", E4, LocalDateTime.of(2028, 2, 29, 23, 31, 0));
    }

    @Test
    @DisplayName("EU11: E2, M11 (1840 min), S2 -> 40,00")
    void eu11() throws EstanciaInvalidaException {
        assertCoste("40.00", E2, LocalDateTime.of(2026, 11, 25, 16, 40, 1));
    }

    @Test
    @DisplayName("EU12: E3, M12 (2925 min), S3 -> 42,30")
    void eu12() throws EstanciaInvalidaException {
        assertCoste("42.30", E3, LocalDateTime.of(2027, 1, 3, 0, 35, 59));
    }

    @Test
    @DisplayName("EU13: E4, M13 (10080 min), S1 -> 140,00")
    void eu13() throws EstanciaInvalidaException {
        assertCoste("140.00", E4, LocalDateTime.of(2028, 3, 6, 23, 30, 0));
    }
}

package es.uclm.esi.iso2.parking.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import es.uclm.esi.iso2.parking.dominio.excepciones.EstanciaInvalidaException;
import es.uclm.esi.iso2.parking.dominio.excepciones.FechaNulaException;
import es.uclm.esi.iso2.parking.dominio.excepciones.SalidaAnteriorAEntradaException;

/**
 * Casos pairwise (apartado 7 del Paso 2): PW1-PW52.
 * Los datos están en src/test/resources/pairwise_p1.csv; una celda vacía es null.
 * Con E1 (entrada nula) la salida se calcula a partir de E2 (24/11/2026 10:00).
 */
@DisplayName("CalculadoraCoste - pairwise")
class CalculadoraCostePairwiseTest {

    private final CalculadoraCoste calculadora = new CalculadoraCoste();

    @ParameterizedTest(name = "{0}: {1}, {2}, {3} -> {6}")
    @DisplayName("PW1-PW52")
    @CsvFileSource(resources = "/pairwise_p1.csv", numLinesToSkip = 1)
    void pairwise(String id, String m, String e, String s,
                  LocalDateTime entrada, LocalDateTime salida, String esperado)
            throws EstanciaInvalidaException {
        switch (esperado) {
            case "FechaNulaException":
                assertThrows(FechaNulaException.class, () -> calculadora.calcularCoste(entrada, salida), id);
                break;
            case "SalidaAnteriorAEntradaException":
                assertThrows(SalidaAnteriorAEntradaException.class,
                        () -> calculadora.calcularCoste(entrada, salida), id);
                break;
            default:
                BigDecimal coste = calculadora.calcularCoste(entrada, salida);
                assertEquals(0, new BigDecimal(esperado).compareTo(coste),
                        () -> id + ": se esperaba " + esperado + " y se obtuvo " + coste);
        }
    }
}

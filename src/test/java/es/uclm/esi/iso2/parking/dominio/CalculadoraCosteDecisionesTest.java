package es.uclm.esi.iso2.parking.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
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
 * Cobertura de decisiones (apartado 8) y MC/DC de D7 (apartado 9) en la parte de dominio:
 * DC1-DC9, MC1 y MC2. Está en el paquete dominio porque calcularCosteDia no es público.
 */
@DisplayName("CalculadoraCoste - decisiones y MC/DC")
class CalculadoraCosteDecisionesTest {

    private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 11, 24, 10, 0);

    private CalculadoraCoste calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraCoste();
    }

    private static void assertImporte(String esperado, BigDecimal obtenido) {
        assertEquals(0, new BigDecimal(esperado).compareTo(obtenido),
                () -> "Se esperaba " + esperado + " y se obtuvo " + obtenido);
    }

    @Test
    @DisplayName("DC1: entrada null (D1 = V) -> FechaNulaException")
    void dc1() {
        assertThrows(FechaNulaException.class, () -> calculadora.calcularCoste(null, ENTRADA));
    }

    @Test
    @DisplayName("DC2: salida null (D1 = F, D2 = V) -> FechaNulaException")
    void dc2() {
        assertThrows(FechaNulaException.class, () -> calculadora.calcularCoste(ENTRADA, null));
    }

    @Test
    @DisplayName("DC3: salida 09:59 anterior a la entrada (D2 = F, D3 = V) -> SalidaAnteriorAEntradaException")
    void dc3() {
        LocalDateTime salida = LocalDateTime.of(2026, 11, 24, 9, 59);
        assertThrows(SalidaAnteriorAEntradaException.class, () -> calculadora.calcularCoste(ENTRADA, salida));
    }

    @Test
    @DisplayName("DC4: salida igual a la entrada (D3, D4, D5, D6, D12 = F) -> 0,00")
    void dc4() throws EstanciaInvalidaException {
        assertImporte("0.00", calculadora.calcularCoste(ENTRADA, ENTRADA));
    }

    @Test
    @DisplayName("DC5: 1441 min y 1 s (D4 = V, D6 = V y F, D7 = F, D8 = V y F) -> 20,10")
    void dc5() throws EstanciaInvalidaException {
        LocalDateTime salida = LocalDateTime.of(2026, 11, 25, 10, 1, 1);
        assertImporte("20.10", calculadora.calcularCoste(ENTRADA, salida));
    }

    @Test
    @DisplayName("DC6: 30 min, max(0, minutos - 30) = 0 -> 0,00")
    void dc6() throws EstanciaInvalidaException {
        LocalDateTime salida = LocalDateTime.of(2026, 11, 24, 10, 30);
        assertImporte("0.00", calculadora.calcularCoste(ENTRADA, salida));
    }

    @Test
    @DisplayName("DC7: calcularCoste((Estancia) null) (D5 = V) -> IllegalArgumentException")
    void dc7() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcularCoste((Estancia) null));
    }

    @Test
    @DisplayName("DC8 / MC3: calcularCosteDia(1441, true) (D7 = V) -> IllegalArgumentException")
    void dc8() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcularCosteDia(1441, true));
    }

    @Test
    @DisplayName("DC9: new CalculadoraCoste(null) (D12 = V) -> IllegalArgumentException")
    void dc9() {
        assertThrows(IllegalArgumentException.class, () -> new CalculadoraCoste(null));
    }

    @Test
    @DisplayName("MC1: calcularCosteDia(100, true) (C1 = F, C2 = F) -> 3,50")
    void mc1() {
        assertImporte("3.50", calculadora.calcularCosteDia(100, true));
    }

    @Test
    @DisplayName("MC2: calcularCosteDia(-1, true) (C1 = V, C2 = F) -> IllegalArgumentException")
    void mc2() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcularCosteDia(-1, true));
    }

    // ---------------------------------------------------------------- Complementarios

    @Test
    @DisplayName("Complementario: getTarifa devuelve la tarifa estándar o la que se pasa al constructor")
    void complementarioGetTarifa() {
        assertSame(Tarifa.ESTANDAR, calculadora.getTarifa());
        Tarifa otra = new Tarifa(0, new BigDecimal("0.10"), new BigDecimal("5.00"));
        assertSame(otra, new CalculadoraCoste(otra).getTarifa());
    }

    @Test
    @DisplayName("Complementario: getters de Estancia y minutos facturables")
    void complementarioEstancia() throws EstanciaInvalidaException {
        LocalDateTime salida = LocalDateTime.of(2026, 11, 24, 10, 30, 1);
        Estancia estancia = new Estancia(ENTRADA, salida);
        assertEquals(ENTRADA, estancia.getEntrada());
        assertEquals(salida, estancia.getSalida());
        assertEquals(31, estancia.getMinutosFacturables());
        assertImporte("0.05", calculadora.calcularCoste(estancia));
    }

    @Test
    @DisplayName("Complementario: mensajes de las excepciones del dominio")
    void complementarioMensajes() {
        FechaNulaException fn = assertThrows(FechaNulaException.class, () -> new Estancia(null, ENTRADA));
        assertEquals("La fecha/hora de entrada no puede ser nula.", fn.getMessage());

        LocalDateTime salida = LocalDateTime.of(2026, 11, 24, 9, 59);
        SalidaAnteriorAEntradaException sa = assertThrows(SalidaAnteriorAEntradaException.class,
                () -> new Estancia(ENTRADA, salida));
        assertEquals("La salida (2026-11-24T09:59) es anterior a la entrada (2026-11-24T10:00).", sa.getMessage());

        IllegalArgumentException ia = assertThrows(IllegalArgumentException.class,
                () -> calculadora.calcularCosteDia(1441, false));
        assertEquals("Minutos del día fuera de rango: 1441", ia.getMessage());
    }
}

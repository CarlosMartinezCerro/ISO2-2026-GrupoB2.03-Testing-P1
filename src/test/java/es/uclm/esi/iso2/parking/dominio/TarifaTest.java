package es.uclm.esi.iso2.parking.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Decisiones D9-D11 del constructor de Tarifa: DC10-DC13 (apartado 8)
 * y los casos MC/DC nuevos MC6, MC9 y MC12 (apartado 9).
 */
@DisplayName("Tarifa - decisiones y MC/DC")
class TarifaTest {

    private static final BigDecimal PRECIO = new BigDecimal("0.05");
    private static final BigDecimal TOPE = new BigDecimal("20.00");

    @Test
    @DisplayName("DC10 / MC5: new Tarifa(-1, 0.05, 20.00) (D9 = V) -> IllegalArgumentException")
    void dc10() {
        assertThrows(IllegalArgumentException.class, () -> new Tarifa(-1, PRECIO, TOPE));
    }

    @Test
    @DisplayName("DC11 / MC8: new Tarifa(30, null, 20.00) (D9 = F, D10 = V) -> IllegalArgumentException")
    void dc11() {
        assertThrows(IllegalArgumentException.class, () -> new Tarifa(30, null, TOPE));
    }

    @Test
    @DisplayName("DC12 / MC11: new Tarifa(30, 0.05, null) (D10 = F, D11 = V) -> IllegalArgumentException")
    void dc12() {
        assertThrows(IllegalArgumentException.class, () -> new Tarifa(30, PRECIO, null));
    }

    @Test
    @DisplayName("DC13 / MC4 / MC7 / MC10: new Tarifa(30, 0.05, 20.00) (D11 = F) -> crea la tarifa")
    void dc13() {
        Tarifa tarifa = new Tarifa(30, PRECIO, TOPE);
        assertEquals(30, tarifa.getMinutosGratis());
        assertEquals(0, PRECIO.compareTo(tarifa.getPrecioMinuto()));
        assertEquals(0, TOPE.compareTo(tarifa.getTopeDiario()));
    }

    @Test
    @DisplayName("MC6: new Tarifa(1441, 0.05, 20.00) (D9: C1 = F, C2 = V) -> IllegalArgumentException")
    void mc6() {
        assertThrows(IllegalArgumentException.class, () -> new Tarifa(1441, PRECIO, TOPE));
    }

    @Test
    @DisplayName("MC9: new Tarifa(30, -0.05, 20.00) (D10: C1 = F, C2 = V) -> IllegalArgumentException")
    void mc9() {
        assertThrows(IllegalArgumentException.class, () -> new Tarifa(30, new BigDecimal("-0.05"), TOPE));
    }

    @Test
    @DisplayName("MC12: new Tarifa(30, 0.05, -1.00) (D11: C1 = F, C2 = V) -> IllegalArgumentException")
    void mc12() {
        assertThrows(IllegalArgumentException.class, () -> new Tarifa(30, PRECIO, new BigDecimal("-1.00")));
    }
}

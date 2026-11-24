package es.uclm.esi.iso2.parking.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import es.uclm.esi.iso2.parking.dominio.excepciones.EstanciaInvalidaException;

/**
 * Calcula el coste de una estancia según una {@link Tarifa}.
 *
 * Interpretación de las reglas de negocio (decisiones de diseño):
 * <ul>
 *   <li>Los minutos se facturan completos: una fracción iniciada cuenta como minuto.</li>
 *   <li>La estancia se divide en bloques de 24 h contados desde la hora de entrada.</li>
 *   <li>Los 30 minutos gratuitos solo se aplican una vez, en el primer bloque.</li>
 *   <li>En cada bloque se cobra 0,05 € por minuto, con un máximo de 20 € por bloque.</li>
 * </ul>
 */
public class CalculadoraCoste implements ICalculadoraCoste {

    private final Tarifa tarifa;

    public CalculadoraCoste() {
        this(Tarifa.ESTANDAR);
    }

    public CalculadoraCoste(Tarifa tarifa) {
        if (tarifa == null) {
            throw new IllegalArgumentException("La tarifa no puede ser nula.");
        }
        this.tarifa = tarifa;
    }

    @Override
    public BigDecimal calcularCoste(LocalDateTime entrada, LocalDateTime salida) throws EstanciaInvalidaException {
        return calcularCoste(new Estancia(entrada, salida));
    }

    @Override
    public BigDecimal calcularCoste(Estancia estancia) {
        if (estancia == null) {
            throw new IllegalArgumentException("La estancia no puede ser nula.");
        }
        long minutosRestantes = estancia.getMinutosFacturables();
        BigDecimal total = BigDecimal.ZERO;
        boolean primerDia = true;

        while (minutosRestantes > 0) {
            long minutosDia = Math.min(minutosRestantes, Tarifa.MINUTOS_POR_DIA);
            total = total.add(calcularCosteDia(minutosDia, primerDia));
            minutosRestantes -= minutosDia;
            primerDia = false;
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Coste de un bloque de como máximo 24 h.
     *
     * @param minutosDia minutos facturables del bloque (0..1440)
     * @param primerDia  si es el primer bloque (se descuentan los minutos gratis)
     */
    BigDecimal calcularCosteDia(long minutosDia, boolean primerDia) {
        if (minutosDia < 0 || minutosDia > Tarifa.MINUTOS_POR_DIA) {
            throw new IllegalArgumentException("Minutos del día fuera de rango: " + minutosDia);
        }
        long minutosCobrables = minutosDia;
        if (primerDia) {
            minutosCobrables = Math.max(0, minutosDia - tarifa.getMinutosGratis());
        }
        BigDecimal coste = tarifa.getPrecioMinuto().multiply(BigDecimal.valueOf(minutosCobrables));
        return coste.min(tarifa.getTopeDiario());
    }

    public Tarifa getTarifa() {
        return tarifa;
    }
}

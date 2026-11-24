package es.uclm.esi.iso2.parking.dominio;

import java.math.BigDecimal;

/**
 * Reglas de negocio de la tarifa. Se encapsulan en una clase propia para que
 * puedan cambiarse sin tocar el algoritmo de cálculo (principio abierto/cerrado).
 */
public final class Tarifa {

    public static final long MINUTOS_POR_DIA = 24L * 60L;

    /** Tarifa del enunciado: 30 min gratis, 0,05 €/min, tope de 20 € por día. */
    public static final Tarifa ESTANDAR = new Tarifa(30, new BigDecimal("0.05"), new BigDecimal("20.00"));

    private final long minutosGratis;
    private final BigDecimal precioMinuto;
    private final BigDecimal topeDiario;

    public Tarifa(long minutosGratis, BigDecimal precioMinuto, BigDecimal topeDiario) {
        if (minutosGratis < 0 || minutosGratis > MINUTOS_POR_DIA) {
            throw new IllegalArgumentException("Los minutos gratis deben estar entre 0 y " + MINUTOS_POR_DIA + ".");
        }
        if (precioMinuto == null || precioMinuto.signum() < 0) {
            throw new IllegalArgumentException("El precio por minuto no puede ser nulo ni negativo.");
        }
        if (topeDiario == null || topeDiario.signum() < 0) {
            throw new IllegalArgumentException("El tope diario no puede ser nulo ni negativo.");
        }
        this.minutosGratis = minutosGratis;
        this.precioMinuto = precioMinuto;
        this.topeDiario = topeDiario;
    }

    public long getMinutosGratis() {
        return minutosGratis;
    }

    public BigDecimal getPrecioMinuto() {
        return precioMinuto;
    }

    public BigDecimal getTopeDiario() {
        return topeDiario;
    }
}

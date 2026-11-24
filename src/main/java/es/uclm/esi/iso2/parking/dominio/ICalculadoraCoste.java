package es.uclm.esi.iso2.parking.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import es.uclm.esi.iso2.parking.dominio.excepciones.EstanciaInvalidaException;

/**
 * Abstracción del cálculo de coste: la interfaz de usuario depende de esta
 * interfaz y no de la implementación concreta (inversión de dependencias).
 */
public interface ICalculadoraCoste {

    /**
     * Devuelve el coste total de la estancia entre la entrada y la salida.
     *
     * @throws EstanciaInvalidaException si alguna fecha es nula o la salida es anterior a la entrada
     */
    BigDecimal calcularCoste(LocalDateTime entrada, LocalDateTime salida) throws EstanciaInvalidaException;

    BigDecimal calcularCoste(Estancia estancia);
}

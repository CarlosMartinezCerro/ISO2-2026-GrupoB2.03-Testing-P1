package es.uclm.esi.iso2.parking.dominio;

import java.time.Duration;
import java.time.LocalDateTime;

import es.uclm.esi.iso2.parking.dominio.excepciones.EstanciaInvalidaException;
import es.uclm.esi.iso2.parking.dominio.excepciones.FechaNulaException;
import es.uclm.esi.iso2.parking.dominio.excepciones.SalidaAnteriorAEntradaException;

/**
 * Estancia de un vehículo en el aparcamiento (ticket de entrada + ticket de salida).
 *
 * Las comprobaciones se hacen en el constructor a través de los métodos de
 * asignación privados, de modo que es imposible construir una Estancia inválida
 * y el objeto es inmutable una vez creado.
 */
public final class Estancia {

    private LocalDateTime entrada;
    private LocalDateTime salida;

    public Estancia(LocalDateTime entrada, LocalDateTime salida) throws EstanciaInvalidaException {
        setEntrada(entrada);
        setSalida(salida);
    }

    private void setEntrada(LocalDateTime entrada) throws FechaNulaException {
        if (entrada == null) {
            throw new FechaNulaException("entrada");
        }
        this.entrada = entrada;
    }

    /** Requiere que la entrada ya esté asignada. */
    private void setSalida(LocalDateTime salida) throws EstanciaInvalidaException {
        if (salida == null) {
            throw new FechaNulaException("salida");
        }
        if (salida.isBefore(this.entrada)) {
            throw new SalidaAnteriorAEntradaException(this.entrada, salida);
        }
        this.salida = salida;
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    public LocalDateTime getSalida() {
        return salida;
    }

    /**
     * Duración de la estancia en minutos facturables: cualquier fracción de
     * minuto iniciada cuenta como minuto completo (redondeo hacia arriba).
     */
    public long getMinutosFacturables() {
        Duration duracion = Duration.between(entrada, salida);
        long minutos = duracion.toMinutes();
        if (!duracion.minusMinutes(minutos).isZero()) {
            minutos++;
        }
        return minutos;
    }
}

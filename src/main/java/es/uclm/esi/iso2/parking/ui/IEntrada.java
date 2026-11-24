package es.uclm.esi.iso2.parking.ui;

/** Fuente de datos de entrada del usuario (teclado, fichero, cadena en tests...). */
public interface IEntrada {

    /**
     * Lee una línea de texto.
     *
     * @throws FinDeEntradaException si no quedan más datos que leer
     */
    String leerLinea() throws FinDeEntradaException;
}

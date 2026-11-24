package es.uclm.esi.iso2.parking.app;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import es.uclm.esi.iso2.parking.dominio.ICalculadoraCoste;
import es.uclm.esi.iso2.parking.dominio.excepciones.EstanciaInvalidaException;
import es.uclm.esi.iso2.parking.ui.Consola;
import es.uclm.esi.iso2.parking.ui.FinDeEntradaException;
import es.uclm.esi.iso2.parking.ui.FormatoFechaInvalidoException;

/**
 * Orquesta la interacción: une la consola con la lógica de dominio, que solo
 * conoce a través de {@link ICalculadoraCoste}. El flujo se controla con excepciones.
 */
public class ControladorParking {

    private final Consola consola;
    private final ICalculadoraCoste calculadora;

    public ControladorParking(Consola consola, ICalculadoraCoste calculadora) {
        this.consola = consola;
        this.calculadora = calculadora;
    }

    public void ejecutar() {
        consola.mostrarMensaje("=== Cálculo del coste de estancia en el aparcamiento ===");
        consola.mostrarMensaje("Tarifa: 30 min gratis, después 0,05 €/min, máximo 20 € por cada 24 h.");
        try {
            do {
                procesarEstancia();
            } while (consola.preguntarSiNo("¿Desea calcular otra estancia?"));
        } catch (FinDeEntradaException e) {
            consola.mostrarMensaje("");
        }
        consola.mostrarMensaje("Fin del programa.");
    }

    /** Pide los dos tickets y muestra el coste; ante datos erróneos, vuelve a pedirlos. */
    void procesarEstancia() throws FinDeEntradaException {
        while (true) {
            try {
                LocalDateTime entrada = consola.pedirFechaHora("Fecha/hora de ENTRADA");
                LocalDateTime salida = consola.pedirFechaHora("Fecha/hora de SALIDA ");
                BigDecimal coste = calculadora.calcularCoste(entrada, salida);
                consola.mostrarImporte("Coste total de la estancia: ", coste);
                return;
            } catch (FormatoFechaInvalidoException | EstanciaInvalidaException e) {
                consola.mostrarError(e.getMessage() + " Vuelva a introducir los datos.");
            }
        }
    }
}

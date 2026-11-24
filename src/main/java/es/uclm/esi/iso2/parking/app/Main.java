package es.uclm.esi.iso2.parking.app;

import es.uclm.esi.iso2.parking.dominio.CalculadoraCoste;
import es.uclm.esi.iso2.parking.ui.Consola;
import es.uclm.esi.iso2.parking.ui.EntradaTeclado;
import es.uclm.esi.iso2.parking.ui.SalidaPantalla;

/** Punto de entrada: compone las dependencias y arranca el controlador. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Consola consola = new Consola(new EntradaTeclado(), new SalidaPantalla());
        new ControladorParking(consola, new CalculadoraCoste()).ejecutar();
    }
}

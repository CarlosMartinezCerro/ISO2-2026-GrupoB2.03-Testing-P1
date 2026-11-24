package es.uclm.esi.iso2.parking.ui;

/** Destino de los mensajes que se muestran al usuario. */
public interface ISalida {

    void escribir(String mensaje);

    void escribirLinea(String mensaje);

    void escribirError(String mensaje);
}

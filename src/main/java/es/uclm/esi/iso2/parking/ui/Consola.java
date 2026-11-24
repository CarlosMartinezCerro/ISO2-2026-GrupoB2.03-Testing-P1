package es.uclm.esi.iso2.parking.ui;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Componente de interfaz de usuario por línea de comandos: pide datos,
 * convierte texto a fecha/hora y formatea importes. No conoce la lógica de dominio.
 */
public class Consola {

    public static final String FORMATO_FECHA = "dd/MM/yyyy HH:mm";

    private static final DateTimeFormatter PARSER =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final Locale ES = Locale.forLanguageTag("es-ES");

    private final IEntrada entrada;
    private final ISalida salida;

    public Consola(IEntrada entrada, ISalida salida) {
        this.entrada = entrada;
        this.salida = salida;
    }

    /** Pide una fecha/hora y la convierte. Una línea vacía se interpreta como "ahora". */
    public LocalDateTime pedirFechaHora(String mensaje) throws FinDeEntradaException, FormatoFechaInvalidoException {
        salida.escribir(mensaje + " [" + FORMATO_FECHA + ", vacío = ahora]: ");
        String texto = entrada.leerLinea();
        if (texto.isEmpty()) {
            return LocalDateTime.now().withSecond(0).withNano(0);
        }
        return parsearFechaHora(texto);
    }

    public static LocalDateTime parsearFechaHora(String texto) throws FormatoFechaInvalidoException {
        if (texto == null) {
            throw new FormatoFechaInvalidoException("null", FORMATO_FECHA);
        }
        try {
            return LocalDateTime.parse(texto.trim(), PARSER);
        } catch (DateTimeParseException e) {
            throw new FormatoFechaInvalidoException(texto, FORMATO_FECHA);
        }
    }

    /** Pregunta sí/no. Acepta s/si/sí/n/no (sin distinguir mayúsculas). */
    public boolean preguntarSiNo(String mensaje) throws FinDeEntradaException {
        while (true) {
            salida.escribir(mensaje + " (s/n): ");
            String r = entrada.leerLinea().toLowerCase(ES);
            if (r.equals("s") || r.equals("si") || r.equals("sí")) {
                return true;
            }
            if (r.equals("n") || r.equals("no")) {
                return false;
            }
            salida.escribirError("Respuesta no válida, escriba 's' o 'n'.");
        }
    }

    public void mostrarImporte(String etiqueta, BigDecimal importe) {
        salida.escribirLinea(etiqueta + formatearImporte(importe));
    }

    public static String formatearImporte(BigDecimal importe) {
        return NumberFormat.getCurrencyInstance(ES).format(importe);
    }

    public void mostrarMensaje(String mensaje) {
        salida.escribirLinea(mensaje);
    }

    public void mostrarError(String mensaje) {
        salida.escribirError(mensaje);
    }
}

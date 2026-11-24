# ISO2-2026-Grupo3B203-Testing-P1

**Problema 1 – Coste de estancia en un aparcamiento**

| Paso | Pareja | Tarea |
|------|--------|-------|
| Paso 1 – Implementa programa | **Pareja 1 (Carlos y Ana)** | Este código (rama `develop`) |
| Paso 2 – Ejercicio teórico | Pareja 2 | Diseño de casos de prueba |
| Paso 3 – Prácticas de laboratorio | Pareja 3 | Tests JUnit (rama `hotfix`), Surefire + JaCoCo |

## Compilar y ejecutar

```bash
mvn clean package
java -jar target/ISO2-2026-Grupo3B203-Testing-P1-1.0.0.jar
```

Tests e informes (Paso 3): `mvn clean test` → JaCoCo en `target/site/jacoco/index.html`;
`mvn surefire-report:report` → informe de Surefire en `target/site/surefire-report.html`.

Formato de fecha/hora: `dd/MM/yyyy HH:mm` (p. ej. `24/11/2026 10:00`). Línea vacía = ahora.

## Estructura

```
es.uclm.esi.iso2.parking
├── dominio                 Lógica de negocio (no conoce la UI)
│   ├── Estancia            Entrada + salida; valida en el constructor
│   ├── Tarifa              Reglas: 30 min gratis, 0,05 €/min, tope 20 €/día
│   ├── ICalculadoraCoste   Interfaz del cálculo
│   ├── CalculadoraCoste    Implementación del cálculo
│   └── excepciones         EstanciaInvalidaException ← FechaNulaException,
│                           SalidaAnteriorAEntradaException
├── ui                      Componente de línea de comandos
│   ├── IEntrada / EntradaTeclado   Lectura de teclado (InputStream inyectable)
│   ├── ISalida / SalidaPantalla    Escritura en pantalla (PrintStream inyectable)
│   ├── Consola             Pide fechas, pregunta s/n, formatea importes
│   └── FormatoFechaInvalidoException, FinDeEntradaException
└── app
    ├── ControladorParking  Une UI y dominio (vía ICalculadoraCoste)
    └── Main                Composición de dependencias
```

## Método principal a probar

`CalculadoraCoste.calcularCoste(LocalDateTime entrada, LocalDateTime salida) : BigDecimal`

```
calcularCoste(entrada, salida):
    estancia ← new Estancia(entrada, salida)       // lanza excepción si es nula o salida < entrada
    minutosRestantes ← estancia.getMinutosFacturables()
    total ← 0 ; primerDia ← true
    mientras minutosRestantes > 0:
        minutosDia ← min(minutosRestantes, 1440)
        total ← total + calcularCosteDia(minutosDia, primerDia)
        minutosRestantes ← minutosRestantes − minutosDia
        primerDia ← false
    devolver redondear(total, 2 decimales)

calcularCosteDia(minutosDia, primerDia):
    si minutosDia < 0 o minutosDia > 1440: lanzar IllegalArgumentException
    cobrables ← minutosDia
    si primerDia: cobrables ← max(0, minutosDia − 30)
    devolver min(cobrables × 0,05, 20)
```

## Decisiones de diseño (es nuestro diseño, es nuestra decisión)

1. **Validación en el constructor**: `Estancia` comprueba nulos y orden de fechas mediante
   setters privados, así no puede existir una estancia inválida y el objeto es inmutable.
2. **Excepciones comprobadas** (`EstanciaInvalidaException` y subclases) para obligar a
   gestionar los errores del dominio; la UI usa `FormatoFechaInvalidoException` y
   `FinDeEntradaException` para controlar el flujo (reintentar / terminar).
3. **Salida igual a entrada** está permitida: coste 0 €.
4. **Minutos facturables**: una fracción de minuto iniciada cuenta como minuto completo
   (10:00:00 → 10:30:01 son 31 min → 0,05 €).
5. **"A partir de ahí"**: se cobran solo los minutos que exceden de 30 (31 min → 0,05 €).
6. **Tope diario**: se aplica por bloques de 24 h contados desde la entrada (no por día
   natural). Los 30 min gratis solo se aplican en el primer bloque. El tope se alcanza a
   los 430 min (7 h 10 min) en el primer bloque y a los 400 min en los siguientes.
7. **Dinero con `BigDecimal`** (nunca `double`) y resultado con 2 decimales.
8. **SOLID**: dominio desacoplado de la UI; el controlador depende de `ICalculadoraCoste`,
   `IEntrada` e `ISalida` (inyectables, por lo que todo se puede probar sin teclado);
   la `Tarifa` es configurable sin tocar el algoritmo.

## Ejemplos verificados

| Entrada | Salida | Coste |
|---|---|---|
| 24/11/2026 10:00 | 24/11/2026 10:00 | 0,00 € |
| 24/11/2026 10:00 | 24/11/2026 10:30 | 0,00 € |
| 24/11/2026 10:00 | 24/11/2026 10:31 | 0,05 € |
| 24/11/2026 10:00 | 24/11/2026 11:00 | 1,50 € |
| 24/11/2026 10:00 | 24/11/2026 17:10 | 20,00 € |
| 24/11/2026 10:00 | 24/11/2026 23:00 | 20,00 € |
| 24/11/2026 10:00 | 26/11/2026 10:45 | 42,25 € |
| 24/11/2026 10:00 | 23/11/2026 10:00 | `SalidaAnteriorAEntradaException` |
| `null` | cualquiera | `FechaNulaException` |

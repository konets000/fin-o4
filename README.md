# Examen Final — Gestión de Colaboradores

Aplicación de consola en Java 17 para administrar los colaboradores de una empresa ficticia. La información se mantiene únicamente en memoria durante la ejecución, como exige el enunciado: no se utilizan archivos de datos, bases de datos ni servicios externos.

## Ejecución

Requisitos: JDK 17 o superior y Apache Maven 3.8 o superior.

Desde la raíz del proyecto:

```bash
mvn clean verify
```

Para empaquetar y ejecutar la aplicación:

```bash
mvn -pl app-gestion-colaboradores clean package
java -jar app-gestion-colaboradores/target/gestion-colaboradores-1.0.0.jar
```

El menú tiene las cinco opciones exigidas. La aplicación vuelve al menú después de cada operación y termina al seleccionar la opción **5. Salir**. Si la entrada estándar se cierra antes, informa la situación y finaliza de forma controlada, sin mostrar una traza de error.

## Funcionalidades del enunciado

1. **Ingresar colaborador:** solicita RUT, nombres, apellido materno, apellido paterno, género, fecha de nacimiento, fecha de ingreso, cargo, departamento y sueldo base. Los campos obligatorios se validan. Ante una entrada numérica o una fecha inválida se explica el error y se vuelve a solicitar el dato.
2. **Ver colaborador:** busca por RUT y muestra sus datos, edad, género, días desde su fecha de ingreso, cargo, departamento y desglose de sueldo líquido. El RUT se normaliza y se presenta automáticamente como `XX.XXX.XXX-X`; no debe ingresarse con puntos ni guion.
3. **Eliminar colaborador:** no borra el objeto. Cambia su estado a inactivo y conserva el registro para el estado de la empresa.
4. **Estado de la empresa:** imprime primero los colaboradores activos y luego los inactivos, con nombre, edad y cargo, siguiendo el formato del ejemplo del examen.
5. **Salir:** termina el ciclo del menú cuando se selecciona la opción 5. El cierre de la entrada estándar también se gestiona de forma controlada.

Los registros se guardan en un `LinkedHashMap` durante la ejecución. El orden de ingreso se conserva y los RUT duplicados se rechazan.

## Reglas de validación

- RUT chileno: se ingresa sin puntos ni guion, valida el dígito verificador módulo 11 y construye la presentación automáticamente.
- Género: solo admite Masculino, Femenino u Otro.
- Fechas: utiliza `LocalDate` y análisis estricto en formato `DD-MM-YYYY`; rechaza fechas inexistentes, nacimientos e ingresos futuros e ingresos anteriores al nacimiento. Las fechas que incumplen estas reglas se vuelven a solicitar.
- Sueldo base: debe ser un número entero no negativo.
- Nombre, apellidos, cargo y departamento: son obligatorios.

## Cálculo del sueldo líquido

El desglose sigue la fórmula indicada en el enunciado. Para un sueldo base de $1.000.000:

| Concepto | Monto |
|---|---:|
| Sueldo base | $1.000.000 |
| Gratificación | +$75.000 |
| Colación | +$20.000 |
| Locomoción | +$35.000 |
| Salud (7% del sueldo base) | -$70.000 |
| AFP (10% del sueldo base) | -$100.000 |
| **Sueldo líquido** | **$960.000** |

Los porcentajes se calculan sobre el sueldo base, que es la base utilizada por esta implementación para ambos descuentos. Los descuentos se redondean al peso más cercano.

## Organización y programación orientada a objetos

- `Persona` es una clase abstracta que concentra nombre, apellidos, género y fecha de nacimiento. Declara el método abstracto `getIdentificador()` y protege sus reglas de estado con setters `final`.
- `Colaborador` hereda de `Persona` y agrega RUT, fecha de ingreso, cargo, departamento, sueldo base y estado activo/inactivo. Implementa `getIdentificador()`.
- `Empresa` administra los colaboradores, comprueba la disponibilidad de RUT y centraliza la desactivación; repetir una desactivación no modifica un registro ya inactivo.
- `LiquidacionSueldo` es un `record` inmutable que representa los componentes del cálculo.
- `Genero` es un `enum` que restringe los valores permitidos.
- `ValidadorRut`, `ValidadorFecha` y `ValidadorTexto` concentran validaciones reutilizables de RUT, fechas y textos obligatorios.
- `MenuConsola` coordina el flujo de las opciones y la lectura validada; `PresentadorConsola` concentra el menú, el formato de detalles y los listados; `Main` inicia la aplicación y gestiona el cierre de la entrada.

### Indicadores de la rúbrica

1. **Exception y otros errores:** las excepciones representan condiciones detectadas durante la ejecución que pueden capturarse y tratarse. Se diferencian de un error sintáctico, que impide compilar, y de uno lógico, donde el programa compila pero produce un resultado incorrecto.
2. **Errores lógicos y sintácticos:** ejemplo sintáctico: omitir el punto y coma en una instrucción Java; el compilador no permite generar el programa. Ejemplo lógico: calcular el sueldo líquido sumando los descuentos en vez de restarlos; el programa compila, pero entrega un monto incorrecto. La misma distinción está documentada junto al cálculo en `LiquidacionSueldo`.
3. **Try/Catch/Finally:** las lecturas numéricas capturan `NumberFormatException`; los validadores y operaciones de negocio utilizan excepciones específicas; `MenuConsola.ejecutarOperacion` emplea `finally` para cerrar cada flujo de operación y volver al menú, mientras `Main` captura el fin de entrada y siempre cierra el `Scanner`.
4. **Métodos y clases con tareas específicas:** el modelo, la administración de la empresa, las validaciones, el cálculo y la interfaz están separados por responsabilidad.
5. **Biblioteca estándar de Java:** se importan `Scanner`, `LocalDate`, `DateTimeFormatter`, `ChronoUnit`, `Map`, `LinkedHashMap`, `List`, `BigDecimal`, `RoundingMode`, `Clock` y otras clases.
6. **Reutilización y refactorización:** el ciclo de lectura, conversión y reintento se concentra en un método genérico; `ValidadorTexto` comparte la normalización de textos entre el menú y el modelo; `ValidadorRut` y `ValidadorFecha` centralizan sus respectivas reglas.
7. **Abstracción:** `Persona` reúne las características comunes de una persona y `Colaborador` modela los datos y comportamientos propios del trabajador.
8. **Encapsulamiento:** los atributos son `private`; se exponen mediante getters y setters públicos con validaciones. El estado cambia mediante `desactivar()`, no por manipulación directa del booleano.
9. **Modificadores:** `public` expone las clases y operaciones necesarias; `private` protege el estado; `protected` limita el constructor de `Persona` a la jerarquía; `abstract` define `Persona` y la base de excepciones de negocio; `final` protege los setters de `Persona` y evita subclases donde no se requieren; `static` identifica validadores y constantes compartidas; `this` distingue campos de parámetros y `super` inicializa los atributos heredados.

## Pruebas automatizadas

Las pruebas JUnit verifican el formato y dígito verificador del RUT, el análisis estricto de fechas y sus reglas temporales, el reintento de fechas inválidas, el rechazo temprano de RUT duplicados, la desactivación idempotente sin eliminación, el fin de entrada sin mensajes engañosos, los modificadores de encapsulamiento, el cálculo del sueldo y un flujo completo del menú. Se ejecutan con `mvn clean verify`.

## Entrega

Para la plataforma, comprime la carpeta del proyecto en ZIP, RAR o 7z y utiliza el nombre exigido por el docente: `ExamenFinal.Apellido.Nombre`. Sustituye Apellido y Nombre por los datos correspondientes antes de subirlo.
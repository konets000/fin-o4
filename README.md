# App Cuenta Corriente – Evaluación Sumativa U3

## 1. Descripción

Este proyecto da continuidad a la aplicación de Cuenta Corriente desarrollada en las evaluaciones anteriores. Permite crear una cuenta, registrar abonos y cargos, consultar el saldo y revisar los movimientos realizados.

En esta versión se incorporan validaciones de datos, un historial limitado a los diez movimientos más recientes y un manejo de excepciones que evita que los errores previstos interrumpan el flujo del programa. También se organiza la solución en módulos Maven y se incluye una biblioteca de excepciones que puede utilizarse desde otras aplicaciones.

El proyecto está desarrollado en **Java 17**. El enunciado incluye algunos nombres de excepciones propios de C#, por lo que se utilizan sus equivalentes en Java:

| Nombre del enunciado | Equivalente en Java |
|---|---|
| `NullReferenceException` | `NullPointerException` |
| `IndexOutOfRangeException` | `ArrayIndexOutOfBoundsException` |
| Error de conversión numérica | `NumberFormatException` |
| Error de análisis de fecha | `DateTimeParseException` |

## 2. Estructura del proyecto

```text
AppCuentaCorriente-U3/
├── excepciones-lib/
│   └── src/main/java/cl/appcuentacorriente/excepciones/
│       ├── ReglaNegocioException.java
│       ├── CantidadNegativaException.java
│       ├── DatoObligatorioException.java
│       └── FechaInvalidaException.java
├── app-cuenta-corriente/
│   └── src/main/java/cl/appcuentacorriente/
│       ├── app/
│       │   ├── Main.java
│       │   └── excepciones/OpcionMenuInvalidaException.java
│       ├── cuentas/CuentaCorriente.java
│       ├── movimientos/
│       │   ├── Movimiento.java
│       │   ├── Abono.java
│       │   ├── Cargo.java
│       │   ├── TipoMovimiento.java
│       │   └── Describible.java
│       └── validacion/
│           ├── ValidadorFecha.java
│           ├── ValidadorCantidad.java
│           └── ValidadorArreglo.java
├── ejemplo-consumidor/
│   └── src/main/java/cl/ejemploconsumidor/Main.java
├── dist/
│   ├── excepciones-lib-1.0.0.jar
│   ├── app-cuenta-corriente-1.0.0.jar
│   └── ejemplo-consumidor-1.0.0.jar
└── pom.xml
```

El proyecto se divide en tres módulos:

- **`excepciones-lib`:** contiene las excepciones de negocio y puede reutilizarse en otros proyectos.
- **`app-cuenta-corriente`:** contiene la cuenta, los movimientos, los validadores y el menú principal.
- **`ejemplo-consumidor`:** es una aplicación independiente que utiliza la biblioteca de excepciones sin depender de las clases de la cuenta corriente.

La separación permite mantener las reglas de negocio de las excepciones independientes de la aplicación que las utiliza.

## 3. Requisitos y ejecución

Para compilar y ejecutar el proyecto se necesita un **JDK 17 o superior** y **Apache Maven**.

Desde la carpeta raíz del proyecto, ejecuta:

```bash
mvn clean install
```

Este comando limpia las compilaciones anteriores, compila los módulos y los instala en el repositorio local de Maven.

Para iniciar la aplicación principal desde Maven:

```bash
mvn -pl app-cuenta-corriente exec:java
```

Para ejecutar la aplicación que utiliza la biblioteca de excepciones:

```bash
mvn -pl ejemplo-consumidor exec:java
```

También se incluyen los archivos JAR compilados dentro de `dist`. Mantén los tres archivos en esa carpeta para que las dependencias puedan localizarse correctamente. Desde la raíz del proyecto, inicia la aplicación principal con:

```bash
java -jar dist/app-cuenta-corriente-1.0.0.jar
```

Al iniciar, `Main` muestra las demostraciones de validación y manejo de excepciones, y después abre el menú interactivo. Para ejecutar solo las demostraciones, sin entrar al menú, utiliza:

```bash
java -jar dist/app-cuenta-corriente-1.0.0.jar --demo-only
```

La aplicación consumidora se puede ejecutar con:

```bash
java -jar dist/ejemplo-consumidor-1.0.0.jar
```

## 4. Decisiones de diseño

### Cuenta y constructores

`CuentaCorriente` tiene tres atributos: `numeroCuenta`, `titular` y `saldo`. El enunciado señala que tanto el número de cuenta como el titular son obligatorios, por lo que ambos se validan al crear el objeto. El saldo es opcional: si no se proporciona, o si se recibe `null`, se inicializa en cero.

Los atributos son privados. `numeroCuenta` también es `final`, porque no debe cambiar después de crear la cuenta; por ese motivo tiene getter, pero no setter. `titular` y `saldo` cuentan con sus respectivos getters y setters. El setter del saldo impide asignar un valor negativo.

La clase sobrescribe `toString()` para mostrar los datos principales de la cuenta. Además, incluye `toString(boolean incluirHistorial)`, una versión sobrecargada que permite incorporar el historial cuando se necesita.

### Abonos, cargos e historial

Los métodos `abonar` y `cargar` tienen dos versiones: una recibe solo la cantidad y utiliza la fecha actual; la otra recibe también la fecha del movimiento.

Las cantidades negativas se rechazan mediante `CantidadNegativaException`, sin modificar el saldo. Una operación con cantidad cero no cambia el saldo ni agrega un movimiento al historial.

Cuando se realiza un cargo superior al saldo disponible, el saldo queda en cero, tal como establece la primera evaluación. En ese caso, el historial conserva la cantidad solicitada para dejar constancia de la operación.

Cada cuenta mantiene un arreglo de tipo `Movimiento` con un máximo de diez registros. Al ingresar un movimiento número once, se elimina el más antiguo y se agrega el nuevo. El método `getMovimientos()` devuelve una copia del arreglo para evitar que otras clases puedan modificar directamente el historial interno.

### Validación de fechas

`ValidadorFecha` utiliza `LocalDate` y `DateTimeFormatter` con resolución estricta para comprobar que la fecha exista y tenga el formato `DD/MM/YYYY`. Por ejemplo, se rechazan `31/04/2026`, `29/02/2025` y `13-12-2026`, mientras que `13/12/2026` es válida.

En el patrón de Java se utiliza `dd/MM/uuuu`. La letra `u` representa el año y permite realizar el análisis estricto de la fecha; `YYYY` tiene un significado distinto en Java, porque representa el año basado en semanas, y no corresponde utilizarlo para esta validación.

## 5. Programación orientada a objetos

La estructura del proyecto aplica los cuatro pilares de la programación orientada a objetos:

1. **Abstracción:** `CuentaCorriente` ofrece operaciones como `abonar`, `cargar` y `getSaldo` sin exponer cómo administra internamente el historial. Por su parte, `Movimiento` representa las características comunes de un movimiento, sin definir si corresponde a un abono o a un cargo.
2. **Encapsulamiento:** los atributos se declaran `private` y se accede a ellos mediante métodos públicos. Por ejemplo, `setSaldo` valida que no se asigne un saldo negativo y `getMovimientos()` entrega una copia del arreglo interno.
3. **Herencia:** `Abono` y `Cargo` heredan de la clase abstracta `Movimiento`. Sus constructores utilizan `super(...)` para inicializar los datos comunes.
4. **Polimorfismo:** el arreglo `Movimiento[]` puede almacenar objetos `Abono` y `Cargo`. Al llamar a `describir()`, se ejecuta la implementación correspondiente al tipo real del objeto.

Además, la interfaz `Describible` define el método `describir()`. Las clases que implementan esta interfaz deben proporcionar su propia versión del método. La interfaz funciona como un contrato común para describir los movimientos.

## 6. Modificadores y referencias a la clase base

En el proyecto se utilizan los siguientes modificadores:

- `public`: permite acceder a clases y métodos desde otros paquetes, siempre que la clase y el miembro sean accesibles.
- `private`: restringe el acceso al interior de la clase. Se utiliza principalmente para proteger los atributos.
- `protected`: permite que las subclases accedan al constructor de `Movimiento`.
- `final`: impide reasignar una variable o referencia. Por ejemplo, `numeroCuenta` no se puede cambiar y la referencia al arreglo de movimientos no se puede reemplazar. Esto no impide modificar los elementos que contiene el arreglo.
- `static`: permite definir miembros asociados a la clase y no a una instancia concreta. Se utiliza, por ejemplo, en constantes y métodos de las clases de validación.
- `abstract`: indica que `Movimiento` es una clase base que no se instancia directamente y que deja la descripción del movimiento a sus subclases.

También se utilizan `this` y `super`. `this` hace referencia al objeto actual y permite distinguir sus atributos de los parámetros, como en `this.saldo = nuevoSaldo`. `super` permite llamar al constructor de la clase superior, como ocurre cuando `Abono` y `Cargo` inicializan la parte común de `Movimiento`.

## 7. Manejo de errores y excepciones

### Diferencia entre errores sintácticos, lógicos y excepciones

- **Error sintáctico:** ocurre cuando el código no respeta las reglas del lenguaje y, por lo tanto, no puede compilar. En `Main` se documenta el ejemplo `int saldo = 100`, al que le falta el punto y coma. No se ejecuta porque impediría compilar el proyecto.
- **Error lógico:** el programa compila y se ejecuta, pero entrega un resultado incorrecto. En `Main` se compara un cálculo defectuoso del saldo con el cálculo correcto. Con un saldo de $100 y un cargo de $30, el cálculo defectuoso devuelve $0, mientras que el correcto devuelve $70.
- **Excepción:** es una situación anómala que ocurre durante la ejecución y que puede capturarse para controlar la respuesta del programa. Por ejemplo, intentar convertir el texto `"dos-mil"` a un entero genera `NumberFormatException`.

### Excepciones específicas y captura genérica

`Exception` es una clase general que sirve como superclase de muchas excepciones. Permite capturar distintos tipos de problemas, pero entrega menos información sobre su causa concreta que una excepción específica.

En `Main` se intenta acceder a una posición inexistente de un arreglo. Primero se captura el problema con `ArrayIndexOutOfBoundsException` y después se repite la operación utilizando `Exception`. Así se observa que ambas capturas pueden manejar el mismo error, pero la primera identifica con mayor precisión qué ocurrió.

El orden de los bloques `catch` también importa: las excepciones específicas deben ir antes que las generales. Si `catch (Exception ...)` se coloca primero, el `catch` específico que aparezca después será inalcanzable y el compilador marcará un error.

La aplicación también utiliza `IndexOutOfBoundsException` en `CuentaCorriente.obtenerMovimiento()`. En ese caso, la excepción se genera desde la validación propia del índice, antes de acceder a una posición no permitida del historial.

### Tipos de excepciones demostrados

En el proyecto se agrupan las excepciones según su origen y la responsabilidad de la clase que las maneja. Esta es una clasificación didáctica, no una división formal de la jerarquía de Java.

- **Excepciones de la plataforma Java:** se muestran `NullPointerException`, `ArrayIndexOutOfBoundsException` y `NumberFormatException`. `Main` ejecuta y captura ejemplos de estos casos. También se comprueba preventivamente que el arreglo de movimientos esté inicializado antes de utilizarlo.
- **Excepciones de la aplicación:** `OpcionMenuInvalidaException` representa una opción numérica que está fuera de las opciones disponibles en el menú. Esta clase extiende `IllegalArgumentException` y se maneja desde la capa de presentación.
- **Excepciones de negocio:** `CantidadNegativaException`, `DatoObligatorioException` y `FechaInvalidaException` representan condiciones que no se permiten en las operaciones de la cuenta corriente.

### Biblioteca de excepciones personalizadas

`ReglaNegocioException` es la clase base de las excepciones de negocio. A partir de ella se definen excepciones más específicas, que pueden capturarse de manera individual o mediante la clase base, utilizando `catch (ReglaNegocioException excepcion)`.

Estas clases se encuentran en el módulo independiente `excepciones-lib`, que Maven empaqueta como un archivo JAR. Su reutilización se demuestra en `ejemplo-consumidor`: esta segunda aplicación importa y utiliza las excepciones de la biblioteca sin depender de `CuentaCorriente` ni de las clases de la aplicación principal.

Para utilizar la biblioteca en otro proyecto Maven, se debe agregar la dependencia `cl.appcuentacorriente:excepciones-lib:1.0.0` y asegurarse de que el JAR esté disponible en un repositorio Maven o instalado en el repositorio local.

La excepción `OpcionMenuInvalidaException` se mantiene en el módulo de la aplicación porque corresponde a una situación propia del menú, no a una regla de negocio que necesite compartir cualquier otro sistema. Por otra parte, `ValidadorCantidad` centraliza la comprobación de cantidades negativas y `ValidadorArreglo` reúne las validaciones de inicialización e índices del historial. Así, estas comprobaciones se pueden reutilizar sin repetir la misma lógica en distintas clases.

## 8. Demostraciones incluidas en Main

Al iniciar el programa, `Main` ejecuta una serie de demostraciones que permiten observar el comportamiento de las operaciones y las validaciones. Entre los casos incluidos se encuentran:

1. Crear una cuenta con saldo inicial y realizar abonos y cargos.
2. Realizar un cargo superior al saldo disponible y comprobar que el saldo queda en cero.
3. Intentar realizar abonos y cargos con cantidades negativas y comprobar que el saldo no cambia.
4. Intentar crear una cuenta con saldo inicial negativo.
5. Ingresar fechas inexistentes o con un formato incorrecto.
6. Intentar convertir un texto a número y capturar `NumberFormatException` mediante el mismo método de conversión utilizado por el menú.
7. Registrar doce movimientos y comprobar que el historial conserva solo los diez más recientes.
8. Solicitar un movimiento con un índice fuera del rango permitido y capturar `IndexOutOfBoundsException`.
9. Comparar la captura de `ArrayIndexOutOfBoundsException` con la captura genérica de `Exception`.
10. Validar una referencia nula de tipo `Movimiento[]` y demostrar la `NullPointerException` que ocurriría al intentar acceder directamente a ella.
11. Ingresar una opción numérica que no existe en el menú y capturar `OpcionMenuInvalidaException`.
12. Comparar un cálculo de saldo con un error lógico con el resultado correcto.
13. Comprobar que los bloques `finally` se ejecutan al finalizar las operaciones y demostraciones correspondientes.
14. Utilizar la biblioteca `excepciones-lib` desde la aplicación independiente `ejemplo-consumidor`.

Estas comprobaciones son demostraciones ejecutables desde `Main`; el proyecto no incluye actualmente una suite de pruebas unitarias con JUnit.

Al terminar las demostraciones, el menú interactivo permite crear una cuenta y probar las operaciones de abono, cargo, consulta de saldo e historial con datos ingresados desde la consola.

La carpeta `dist` incluye los tres archivos JAR necesarios para ejecutar las aplicaciones. No se incluyen los directorios de compilación intermedios (`target`) ni archivos de salida de ejecuciones anteriores.
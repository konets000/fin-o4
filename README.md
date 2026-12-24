# Aplicación de Cuenta Corriente — Evaluación Sumativa U3

Proyecto académico de Programación Orientada a Objetos, desarrollado en Java 17 y organizado como un reactor Maven de tres módulos.

## Módulos

- **`excepciones-lib`**: biblioteca reutilizable con `ReglaNegocioException`, `CantidadNegativaException`, `DatoObligatorioException` y `FechaInvalidaException`.
- **`app-cuenta-corriente`**: aplicación principal, modelo de cuenta, movimientos, validadores, menú de consola y pruebas JUnit.
- **`ejemplo-consumidor`**: aplicación independiente que demuestra el uso de `excepciones-lib` sin depender de las clases de la cuenta corriente.

Las fuentes están en `src/main/java` y las pruebas en `src/test/java`. Los archivos compilados y los JAR generados no se versionan.

## Requisitos

- JDK 17 o superior.
- Apache Maven 3.8 o superior.

Comprueba las versiones con `java -version` y `mvn -version`.

## Compilar y probar todo el proyecto

Desde la raíz:

```bash
mvn clean verify
```

El comando compila los tres módulos en el orden correcto y ejecuta las pruebas automatizadas. La compilación de integración continua ejecuta el mismo comando con Java 17.

## Ejecutar la aplicación principal

Para generar el JAR ejecutable con sus dependencias:

```bash
mvn -pl app-cuenta-corriente -am clean package
java -jar app-cuenta-corriente/target/app-cuenta-corriente-1.0.0.jar
```

El programa ejecuta primero sus demostraciones y luego abre el menú interactivo. Para ejecutar únicamente las demostraciones:

```bash
java -jar app-cuenta-corriente/target/app-cuenta-corriente-1.0.0.jar --demo-only
```

También se puede ejecutar desde Maven después de instalar los módulos:

```bash
mvn clean install
mvn -pl app-cuenta-corriente exec:java
```

## Ejecutar el consumidor de la biblioteca

```bash
mvn -pl ejemplo-consumidor -am clean package
java -jar ejemplo-consumidor/target/ejemplo-consumidor-1.0.0.jar
```

## Reglas principales implementadas

- Número de cuenta y titular obligatorios; saldo inicial opcional y, si se omite o recibe `null`, igual a cero.
- Abonos y cargos negativos rechazados mediante una excepción de negocio.
- Operaciones con cantidad cero sin alterar el saldo ni agregar movimientos.
- Los cargos superiores al saldo disponible dejan el saldo en cero y conservan en el historial el importe solicitado.
- Historial FIFO limitado a los diez movimientos más recientes; el arreglo devuelto por el getter es una copia.
- Fechas reales en formato estricto `DD/MM/YYYY`.
- Clases `Abono` y `Cargo` derivadas de `Movimiento`, almacenadas mediante el tipo base y descritas polimórficamente.
- Excepciones de negocio reutilizadas desde un módulo independiente.

## Pruebas

Las pruebas JUnit verifican las operaciones, límites del historial, encapsulamiento del arreglo, desbordamiento de saldo y validación estricta de fechas. También se conserva en `Main` una serie de demostraciones explicativas para la evaluación.

## Documentos de la evaluación

El enunciado y la rúbrica originales se conservan en la raíz del repositorio como referencia.

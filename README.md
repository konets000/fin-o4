# Gestión de colaboradores

Aplicación de consola desarrollada en Java 17 para administrar los colaboradores de una empresa. Permite registrar personas, consultar sus datos, desactivarlas y revisar el estado de la empresa.

Los registros se mantienen en memoria: al cerrar el programa, la información ingresada se pierde.

## Requisitos

- JDK 17 o superior.
- Apache Maven 3.8 o superior.

## Ejecutar el proyecto

Desde la carpeta raíz:

```bash
mvn clean verify
```

Para generar el JAR y ejecutar la aplicación:

```bash
mvn -pl app-gestion-colaboradores clean package
java -jar app-gestion-colaboradores/target/gestion-colaboradores-1.0.0.jar
```

## ¿Qué permite hacer?

El menú ofrece cinco opciones:

1. **Ingresar un colaborador:** solicita sus datos personales, laborales y sueldo base.
2. **Ver un colaborador:** busca por RUT y muestra sus datos junto con el cálculo del sueldo líquido.
3. **Eliminar un colaborador:** lo marca como inactivo, pero conserva sus datos.
4. **Ver el estado de la empresa:** muestra primero a los colaboradores activos y después a los inactivos.
5. **Salir:** cierra la aplicación.

El RUT se ingresa sin puntos ni guion. El programa lo valida y lo muestra con el formato habitual. No permite registrar dos colaboradores con el mismo RUT.

## Validaciones

El programa comprueba que los campos obligatorios tengan contenido, que el sueldo sea un número entero no negativo y que el género corresponda a una de las opciones disponibles: Masculino, Femenino u Otro.

Las fechas deben ingresarse en formato `DD-MM-AAAA` y ser válidas. No se aceptan fechas futuras ni una fecha de ingreso anterior al nacimiento. Cuando un dato no cumple las reglas, se informa el motivo y se solicita nuevamente.

## Cálculo del sueldo líquido

Al sueldo base se agregan $75.000 de gratificación, $20.000 de colación y $35.000 de locomoción. Luego se descuentan salud (7%) y AFP (10%), ambos calculados sobre el sueldo base.

Por ejemplo, para un sueldo base de $1.000.000:

| Concepto | Monto |
|---|---:|
| Sueldo base | $1.000.000 |
| Gratificación | +$75.000 |
| Colación | +$20.000 |
| Locomoción | +$35.000 |
| Salud | -$70.000 |
| AFP | -$100.000 |
| **Sueldo líquido** | **$960.000** |

## Organización del proyecto

El código está separado por responsabilidades: el modelo representa a las personas y sus datos, `Empresa` administra los registros, los validadores concentran las reglas de entrada y la aplicación de consola gestiona el menú y la presentación de la información.

## Pruebas

El proyecto incluye pruebas automatizadas con JUnit para las validaciones, el registro y desactivación de colaboradores, el cálculo del sueldo y el funcionamiento del menú. Para ejecutarlas:

```bash
mvn clean verify
```
